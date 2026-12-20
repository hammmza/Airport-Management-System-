package com.airport.rh.service;

import com.airport.auth.entity.Utilisateur;
import com.airport.auth.repository.UtilisateurRepository;
import com.airport.common.crud.CrudService;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.util.Enums;
import com.airport.common.util.Textes;
import com.airport.rh.dto.RhDto.ContratRequest;
import com.airport.rh.dto.RhDto.ContratResponse;
import com.airport.rh.dto.RhDto.DepartementRequest;
import com.airport.rh.dto.RhDto.DepartementResponse;
import com.airport.rh.dto.RhDto.EmployeRequest;
import com.airport.rh.dto.RhDto.EmployeResponse;
import com.airport.rh.dto.RhDto.PosteRequest;
import com.airport.rh.dto.RhDto.PosteResponse;
import com.airport.rh.entity.BadgeAcces;
import com.airport.rh.entity.ContratEmploye;
import com.airport.rh.entity.Departement;
import com.airport.rh.entity.Employe;
import com.airport.rh.entity.PosteEmploye;
import com.airport.rh.repository.BadgeAccesRepository;
import com.airport.rh.repository.ContratEmployeRepository;
import com.airport.rh.repository.DepartementRepository;
import com.airport.rh.repository.EmployeRepository;
import com.airport.rh.repository.PosteEmployeRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Departments, positions, employees and employment contracts. */
public final class OrganisationServices {

    private OrganisationServices() {
    }

    /** Departments (shared table). A department that still has employees or positions cannot be deleted (409). */
    @Service
    public static class DepartementService extends CrudService<Departement, DepartementRequest, DepartementResponse> {
        private final DepartementRepository repository;
        private final EmployeRepository employeRepository;

        public DepartementService(DepartementRepository repository, EmployeRepository employeRepository) {
            this.repository = repository;
            this.employeRepository = employeRepository;
        }

        @Override protected JpaRepository<Departement, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Département"; }
        @Override protected Departement newEntity() { return new Departement(); }
        @Override protected Sort sort() { return Sort.by("nom"); }

        @Override
        protected void apply(DepartementRequest request, Departement entity) {
            entity.setCode(Textes.majuscules(request.code()));
            entity.setNom(request.nom().trim());
            entity.setDescription(Textes.nettoyer(request.description()));
        }

        @Override
        protected DepartementResponse toResponse(Departement entity) {
            long effectif = entity.getId() == null ? 0 : employeRepository.findAll().stream()
                    .filter(e -> Objects.equals(e.getDepartement().getId(), entity.getId())
                            && e.getStatut() != Employe.Statut.SORTI)
                    .count();
            return DepartementResponse.from(entity, effectif);
        }
    }

    @Service
    public static class PosteService extends CrudService<PosteEmploye, PosteRequest, PosteResponse> {
        private final PosteEmployeRepository repository;
        private final DepartementRepository departementRepository;

        public PosteService(PosteEmployeRepository repository, DepartementRepository departementRepository) {
            this.repository = repository;
            this.departementRepository = departementRepository;
        }

        @Override protected JpaRepository<PosteEmploye, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Poste"; }
        @Override protected PosteEmploye newEntity() { return new PosteEmploye(); }
        @Override protected Sort sort() { return Sort.by("intitule"); }

        @Override
        protected List<PosteEmploye> search(Map<String, String> filters) {
            Long departementId = filterLong(filters, "departementId");
            return repository.findAll(sort()).stream()
                    .filter(p -> departementId == null || Objects.equals(p.getDepartement().getId(), departementId))
                    .toList();
        }

        @Override
        protected void apply(PosteRequest request, PosteEmploye entity) {
            if (request.salaireMin() != null && request.salaireMax() != null
                    && request.salaireMax().compareTo(request.salaireMin()) < 0) {
                throw new BusinessRuleException("Le salaire maximum est inférieur au minimum.");
            }
            entity.setCode(Textes.majuscules(request.code()));
            entity.setIntitule(request.intitule().trim());
            entity.setDepartement(trouver(departementRepository, request.departementId(), "Département"));
            entity.setNiveau(Enums.required(PosteEmploye.Niveau.class, request.niveau(), "Niveau"));
            entity.setSalaireMin(request.salaireMin());
            entity.setSalaireMax(request.salaireMax());
        }

        @Override
        protected PosteResponse toResponse(PosteEmploye entity) {
            return PosteResponse.from(entity);
        }
    }

    /**
     * Employees. Rules: the position belongs to the employee's department; an application account is
     * linked to at most one employee; an employee who leaves (SORTI) has his active badge suspended.
     */
    @Service
    public static class EmployeService extends CrudService<Employe, EmployeRequest, EmployeResponse> {
        private final EmployeRepository repository;
        private final DepartementRepository departementRepository;
        private final PosteEmployeRepository posteRepository;
        private final UtilisateurRepository utilisateurRepository;
        private final BadgeAccesRepository badgeRepository;

        public EmployeService(EmployeRepository repository, DepartementRepository departementRepository,
                              PosteEmployeRepository posteRepository, UtilisateurRepository utilisateurRepository,
                              BadgeAccesRepository badgeRepository) {
            this.repository = repository;
            this.departementRepository = departementRepository;
            this.posteRepository = posteRepository;
            this.utilisateurRepository = utilisateurRepository;
            this.badgeRepository = badgeRepository;
        }

        @Override protected JpaRepository<Employe, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Employé"; }
        @Override protected Employe newEntity() { return new Employe(); }
        @Override protected Sort sort() { return Sort.by("nom", "prenom"); }

        @Override
        protected List<Employe> search(Map<String, String> filters) {
            Long departementId = filterLong(filters, "departementId");
            String statut = filter(filters, "statut");
            return repository.findAll(sort()).stream()
                    .filter(e -> departementId == null || Objects.equals(e.getDepartement().getId(), departementId))
                    .filter(e -> statut == null || e.getStatut().name().equals(statut))
                    .toList();
        }

        @Override
        protected void apply(EmployeRequest request, Employe employe) {
            Departement departement = trouver(departementRepository, request.departementId(), "Département");
            PosteEmploye poste = trouver(posteRepository, request.posteId(), "Poste");
            if (!Objects.equals(poste.getDepartement().getId(), departement.getId())) {
                throw new BusinessRuleException("Le poste « " + poste.getIntitule() + " » n'est pas dans le département "
                        + departement.getNom() + ".");
            }
            Utilisateur compte = trouver(utilisateurRepository, request.utilisateurId(), "Utilisateur");
            if (compte != null) {
                repository.findByUtilisateurId(compte.getId())
                        .filter(autre -> !Objects.equals(autre.getId(), employe.getId()))
                        .ifPresent(autre -> {
                            throw new BusinessRuleException("Le compte " + compte.getEmail() + " est déjà lié à "
                                    + autre.nomComplet() + ".");
                        });
            }
            Employe.Statut statut = Enums.parse(Employe.Statut.class, request.statut(), "Statut");
            employe.setMatricule(Textes.majuscules(request.matricule()));
            employe.setNom(request.nom().trim());
            employe.setPrenom(request.prenom().trim());
            employe.setEmail(request.email().trim().toLowerCase());
            employe.setTelephone(Textes.nettoyer(request.telephone()));
            employe.setDateNaissance(request.dateNaissance());
            employe.setDateEmbauche(request.dateEmbauche());
            employe.setDepartement(departement);
            employe.setPoste(poste);
            employe.setUtilisateur(compte);
            employe.setStatut(statut != null ? statut : Employe.Statut.ACTIF);
            if (employe.getId() != null && employe.getStatut() == Employe.Statut.SORTI) {
                badgeRepository.findAll().stream()
                        .filter(b -> Objects.equals(b.getEmploye().getId(), employe.getId())
                                && b.getStatut() == BadgeAcces.Statut.ACTIF)
                        .forEach(b -> b.setStatut(BadgeAcces.Statut.SUSPENDU));
            }
        }

        @Override
        protected EmployeResponse toResponse(Employe entity) {
            return EmployeResponse.from(entity);
        }
    }

    /**
     * Employment contracts. Rules: a fixed-term contract (CDD, STAGE, INTERIM) has an end date;
     * the contracts of one employee never overlap; a contract starts on or after the hiring date.
     */
    @Service
    public static class ContratEmployeService extends CrudService<ContratEmploye, ContratRequest, ContratResponse> {
        private final ContratEmployeRepository repository;
        private final EmployeRepository employeRepository;
        private final Clock clock;

        public ContratEmployeService(ContratEmployeRepository repository, EmployeRepository employeRepository,
                                     Clock clock) {
            this.repository = repository;
            this.employeRepository = employeRepository;
            this.clock = clock;
        }

        @Override protected JpaRepository<ContratEmploye, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Contrat"; }
        @Override protected ContratEmploye newEntity() { return new ContratEmploye(); }
        @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "dateDebut"); }

        @Override
        protected List<ContratEmploye> search(Map<String, String> filters) {
            Long employeId = filterLong(filters, "employeId");
            return repository.findAll(sort()).stream()
                    .filter(c -> employeId == null || Objects.equals(c.getEmploye().getId(), employeId))
                    .toList();
        }

        @Override
        protected void apply(ContratRequest request, ContratEmploye contrat) {
            ContratEmploye.Type type = Enums.required(ContratEmploye.Type.class, request.typeContrat(), "Type de contrat");
            if (type != ContratEmploye.Type.CDI && request.dateFin() == null) {
                throw new BusinessRuleException("Un contrat " + type + " doit avoir une date de fin.");
            }
            if (request.dateFin() != null && request.dateFin().isBefore(request.dateDebut())) {
                throw new BusinessRuleException("La fin du contrat est avant son début.");
            }
            Employe employe = trouver(employeRepository, request.employeId(), "Employé");
            if (request.dateDebut().isBefore(employe.getDateEmbauche())) {
                throw new BusinessRuleException("Le contrat commence avant la date d'embauche ("
                        + employe.getDateEmbauche() + ").");
            }
            LocalDate fin = request.dateFin() != null ? request.dateFin() : LocalDate.MAX;
            boolean chevauche = repository.findByEmployeId(employe.getId()).stream()
                    .filter(c -> !Objects.equals(c.getId(), contrat.getId()))
                    .anyMatch(c -> !c.getDateDebut().isAfter(fin)
                            && !request.dateDebut().isAfter(c.getDateFin() != null ? c.getDateFin() : LocalDate.MAX));
            if (chevauche) {
                throw new BusinessRuleException(employe.nomComplet() + " a déjà un contrat sur cette période.");
            }
            contrat.setEmploye(employe);
            contrat.setTypeContrat(type);
            contrat.setDateDebut(request.dateDebut());
            contrat.setDateFin(request.dateFin());
            contrat.setSalaireMensuel(request.salaireMensuel());
        }

        @Override
        protected ContratResponse toResponse(ContratEmploye entity) {
            return ContratResponse.from(entity, LocalDate.now(clock));
        }
    }
}
