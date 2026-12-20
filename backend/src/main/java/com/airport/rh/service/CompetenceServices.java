package com.airport.rh.service;

import com.airport.common.crud.ChangementStatutRequest;
import com.airport.common.crud.CrudService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.util.Enums;
import com.airport.common.util.Textes;
import com.airport.rh.dto.RhDto.CompetenceRequest;
import com.airport.rh.dto.RhDto.CompetenceResponse;
import com.airport.rh.dto.RhDto.EmployeCompetenceRequest;
import com.airport.rh.dto.RhDto.EmployeCompetenceResponse;
import com.airport.rh.dto.RhDto.FormationRequest;
import com.airport.rh.dto.RhDto.FormationResponse;
import com.airport.rh.dto.RhDto.InscriptionRequest;
import com.airport.rh.dto.RhDto.InscriptionResponse;
import com.airport.rh.entity.Competence;
import com.airport.rh.entity.Employe;
import com.airport.rh.entity.EmployeCompetence;
import com.airport.rh.entity.EmployeFormation;
import com.airport.rh.entity.Formation;
import com.airport.rh.repository.CompetenceRepository;
import com.airport.rh.repository.EmployeCompetenceRepository;
import com.airport.rh.repository.EmployeFormationRepository;
import com.airport.rh.repository.EmployeRepository;
import com.airport.rh.repository.FormationRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Skills, clearances, training sessions and registrations. */
public final class CompetenceServices {

    private CompetenceServices() {
    }

    /** Expiry of a skill obtained on a date (null when the skill never expires). */
    static LocalDate expiration(Competence competence, LocalDate obtention) {
        return competence.getValiditeMois() == null ? null : obtention.plusMonths(competence.getValiditeMois());
    }

    @Service
    public static class CompetenceService extends CrudService<Competence, CompetenceRequest, CompetenceResponse> {
        private final CompetenceRepository repository;

        public CompetenceService(CompetenceRepository repository) {
            this.repository = repository;
        }

        @Override protected JpaRepository<Competence, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Compétence"; }
        @Override protected Competence newEntity() { return new Competence(); }
        @Override protected Sort sort() { return Sort.by("libelle"); }

        @Override
        protected void apply(CompetenceRequest request, Competence entity) {
            entity.setCode(Textes.majuscules(request.code()));
            entity.setLibelle(request.libelle().trim());
            entity.setCategorie(Enums.required(Competence.Categorie.class, request.categorie(), "Catégorie"));
            entity.setValiditeMois(request.validiteMois());
        }

        @Override
        protected CompetenceResponse toResponse(Competence entity) {
            return CompetenceResponse.from(entity);
        }
    }

    /**
     * Skills of employees. One line per employee and skill; the expiry date is computed from the
     * skill's validity. Filters: ?employeId=, ?expirant=true (expired or expiring within 30 days).
     */
    @Service
    public static class EmployeCompetenceService
            extends CrudService<EmployeCompetence, EmployeCompetenceRequest, EmployeCompetenceResponse> {
        private final EmployeCompetenceRepository repository;
        private final EmployeRepository employeRepository;
        private final CompetenceRepository competenceRepository;
        private final Clock clock;

        public EmployeCompetenceService(EmployeCompetenceRepository repository, EmployeRepository employeRepository,
                                        CompetenceRepository competenceRepository, Clock clock) {
            this.repository = repository;
            this.employeRepository = employeRepository;
            this.competenceRepository = competenceRepository;
            this.clock = clock;
        }

        @Override protected JpaRepository<EmployeCompetence, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Compétence d'employé"; }
        @Override protected EmployeCompetence newEntity() { return new EmployeCompetence(); }

        @Override
        protected List<EmployeCompetence> search(Map<String, String> filters) {
            Long employeId = filterLong(filters, "employeId");
            boolean expirant = "true".equals(filter(filters, "expirant"));
            LocalDate limite = LocalDate.now(clock).plusDays(30);
            return repository.findAll(sort()).stream()
                    .filter(ec -> employeId == null || Objects.equals(ec.getEmploye().getId(), employeId))
                    .filter(ec -> !expirant || (ec.getDateExpiration() != null && !ec.getDateExpiration().isAfter(limite)))
                    .toList();
        }

        @Override
        protected void apply(EmployeCompetenceRequest request, EmployeCompetence ec) {
            Employe employe = trouver(employeRepository, request.employeId(), "Employé");
            Competence competence = trouver(competenceRepository, request.competenceId(), "Compétence");
            repository.findFirstByEmployeIdAndCompetenceId(employe.getId(), competence.getId())
                    .filter(autre -> !Objects.equals(autre.getId(), ec.getId()))
                    .ifPresent(autre -> {
                        throw new BusinessRuleException(employe.nomComplet() + " a déjà la compétence « "
                                + competence.getLibelle() + " » : modifiez-la.");
                    });
            if (request.dateObtention().isAfter(LocalDate.now(clock))) {
                throw new BusinessRuleException("La date d'obtention ne peut pas être dans le futur.");
            }
            ec.setEmploye(employe);
            ec.setCompetence(competence);
            ec.setNiveau(Enums.required(EmployeCompetence.Niveau.class, request.niveau(), "Niveau"));
            ec.setDateObtention(request.dateObtention());
            ec.setDateExpiration(expiration(competence, request.dateObtention()));
        }

        @Override
        protected EmployeCompetenceResponse toResponse(EmployeCompetence entity) {
            return EmployeCompetenceResponse.from(entity, LocalDate.now(clock));
        }
    }

    @Service
    public static class FormationService extends CrudService<Formation, FormationRequest, FormationResponse> {
        private final FormationRepository repository;
        private final CompetenceRepository competenceRepository;
        private final EmployeFormationRepository inscriptionRepository;

        public FormationService(FormationRepository repository, CompetenceRepository competenceRepository,
                                EmployeFormationRepository inscriptionRepository) {
            this.repository = repository;
            this.competenceRepository = competenceRepository;
            this.inscriptionRepository = inscriptionRepository;
        }

        @Override protected JpaRepository<Formation, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Formation"; }
        @Override protected Formation newEntity() { return new Formation(); }
        @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "dateDebut"); }

        @Override
        protected void apply(FormationRequest request, Formation formation) {
            if (request.dateFin().isBefore(request.dateDebut())) {
                throw new BusinessRuleException("La formation finit avant de commencer.");
            }
            if (formation.getId() != null && request.placesMax() < inscriptionRepository.countByFormationId(formation.getId())) {
                throw new BusinessRuleException("Il y a déjà plus d'inscrits que de places demandées.");
            }
            formation.setCode(Textes.majuscules(request.code()));
            formation.setIntitule(request.intitule().trim());
            formation.setOrganisme(Textes.nettoyer(request.organisme()));
            formation.setCompetence(trouver(competenceRepository, request.competenceId(), "Compétence"));
            formation.setDureeHeures(request.dureeHeures());
            formation.setDateDebut(request.dateDebut());
            formation.setDateFin(request.dateFin());
            formation.setPlacesMax(request.placesMax());
        }

        @Override
        protected FormationResponse toResponse(Formation entity) {
            long inscrits = entity.getId() == null ? 0 : inscriptionRepository.countByFormationId(entity.getId());
            return FormationResponse.from(entity, inscrits);
        }
    }

    /**
     * Registrations. Rules: no more registrations than places; an employee is registered once;
     * VALIDEE (after the end of the session) gives the training's skill to the employee
     * (created, or renewed from the end date of the session).
     */
    @Service
    public static class InscriptionService extends CrudService<EmployeFormation, InscriptionRequest, InscriptionResponse> {
        private final EmployeFormationRepository repository;
        private final FormationRepository formationRepository;
        private final EmployeRepository employeRepository;
        private final EmployeCompetenceRepository employeCompetenceRepository;
        private final Clock clock;

        public InscriptionService(EmployeFormationRepository repository, FormationRepository formationRepository,
                                  EmployeRepository employeRepository,
                                  EmployeCompetenceRepository employeCompetenceRepository, Clock clock) {
            this.repository = repository;
            this.formationRepository = formationRepository;
            this.employeRepository = employeRepository;
            this.employeCompetenceRepository = employeCompetenceRepository;
            this.clock = clock;
        }

        @Override protected JpaRepository<EmployeFormation, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Inscription"; }
        @Override protected EmployeFormation newEntity() { return new EmployeFormation(); }

        @Override
        protected List<EmployeFormation> search(Map<String, String> filters) {
            Long formationId = filterLong(filters, "formationId");
            return repository.findAll(sort()).stream()
                    .filter(i -> formationId == null || Objects.equals(i.getFormation().getId(), formationId))
                    .toList();
        }

        @Override
        protected void apply(InscriptionRequest request, EmployeFormation inscription) {
            if (inscription.getId() != null) {
                throw new BusinessRuleException("Une inscription ne se modifie pas : changez son statut ou supprimez-la.");
            }
            Formation formation = trouver(formationRepository, request.formationId(), "Formation");
            Employe employe = trouver(employeRepository, request.employeId(), "Employé");
            if (repository.existsByFormationIdAndEmployeId(formation.getId(), employe.getId())) {
                throw new BusinessRuleException(employe.nomComplet() + " est déjà inscrit(e) à cette formation.");
            }
            if (repository.countByFormationId(formation.getId()) >= formation.getPlacesMax()) {
                throw new BusinessRuleException("La formation est complète (" + formation.getPlacesMax() + " places).");
            }
            inscription.setFormation(formation);
            inscription.setEmploye(employe);
        }

        /** POST /api/rh/inscriptions/{id}/statut : SUIVIE, VALIDEE or ABSENT. */
        @Transactional
        public InscriptionResponse changerStatut(Long id, ChangementStatutRequest request) {
            EmployeFormation inscription = findEntity(id);
            EmployeFormation.Statut nouveau = Enums.required(EmployeFormation.Statut.class, request.statut(), "Statut");
            Formation formation = inscription.getFormation();
            if (nouveau == EmployeFormation.Statut.VALIDEE) {
                if (formation.getDateFin().isAfter(LocalDate.now(clock))) {
                    throw new BusinessRuleException("La formation n'est pas terminée : elle ne peut pas encore être validée.");
                }
                if (formation.getCompetence() != null) {
                    attribuerCompetence(inscription.getEmploye(), formation.getCompetence(), formation.getDateFin());
                }
            }
            inscription.setStatut(nouveau);
            return toResponse(inscription);
        }

        private void attribuerCompetence(Employe employe, Competence competence, LocalDate obtention) {
            EmployeCompetence ec = employeCompetenceRepository
                    .findFirstByEmployeIdAndCompetenceId(employe.getId(), competence.getId())
                    .orElseGet(() -> {
                        EmployeCompetence nouvelle = new EmployeCompetence();
                        nouvelle.setEmploye(employe);
                        nouvelle.setCompetence(competence);
                        nouvelle.setNiveau(EmployeCompetence.Niveau.CONFIRME);
                        return nouvelle;
                    });
            ec.setDateObtention(obtention);
            ec.setDateExpiration(expiration(competence, obtention));
            employeCompetenceRepository.save(ec);
        }

        @Override
        protected InscriptionResponse toResponse(EmployeFormation entity) {
            return InscriptionResponse.from(entity);
        }
    }
}
