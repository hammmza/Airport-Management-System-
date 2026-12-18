package com.airport.rh.service;

import com.airport.common.crud.CrudService;
import com.airport.common.crud.Indicateur;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.exception.ResourceNotFoundException;
import com.airport.common.util.CodeGenerator;
import com.airport.common.util.Enums;
import com.airport.common.util.Textes;
import com.airport.operations.repository.TerminalRepository;
import com.airport.rh.dto.RhDto.AutorisationRequest;
import com.airport.rh.dto.RhDto.AutorisationResponse;
import com.airport.rh.dto.RhDto.BadgeRequest;
import com.airport.rh.dto.RhDto.BadgeResponse;
import com.airport.rh.dto.RhDto.ControleAccesRequest;
import com.airport.rh.dto.RhDto.JournalAccesResponse;
import com.airport.rh.dto.RhDto.ZoneRequest;
import com.airport.rh.dto.RhDto.ZoneResponse;
import com.airport.rh.entity.AutorisationZone;
import com.airport.rh.entity.BadgeAcces;
import com.airport.rh.entity.Competence;
import com.airport.rh.entity.DemandeConge;
import com.airport.rh.entity.Employe;
import com.airport.rh.entity.JournalAccesZone;
import com.airport.rh.entity.ZoneAeroport;
import com.airport.rh.repository.AutorisationZoneRepository;
import com.airport.rh.repository.BadgeAccesRepository;
import com.airport.rh.repository.DemandeCongeRepository;
import com.airport.rh.repository.EmployeCompetenceRepository;
import com.airport.rh.repository.EmployeRepository;
import com.airport.rh.repository.JournalAccesZoneRepository;
import com.airport.rh.repository.PointageRepository;
import com.airport.rh.repository.ZoneAeroportRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Airport zones, access badges, zone authorisations, badge reader and HR dashboard. */
public final class AccesServices {

    private AccesServices() {
    }

    /** true if the employee holds a valid SURETE (security) skill on that day. */
    static boolean habilitationSurete(EmployeCompetenceRepository repository, Long employeId, LocalDate jour) {
        return repository.findByEmployeId(employeId).stream()
                .anyMatch(ec -> ec.getCompetence().getCategorie() == Competence.Categorie.SURETE && ec.estValideLe(jour));
    }

    @Service
    public static class ZoneService extends CrudService<ZoneAeroport, ZoneRequest, ZoneResponse> {
        private final ZoneAeroportRepository repository;
        private final TerminalRepository terminalRepository;

        public ZoneService(ZoneAeroportRepository repository, TerminalRepository terminalRepository) {
            this.repository = repository;
            this.terminalRepository = terminalRepository;
        }

        @Override protected JpaRepository<ZoneAeroport, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Zone"; }
        @Override protected ZoneAeroport newEntity() { return new ZoneAeroport(); }
        @Override protected Sort sort() { return Sort.by("code"); }

        @Override
        protected void apply(ZoneRequest request, ZoneAeroport zone) {
            zone.setCode(Textes.majuscules(request.code()));
            zone.setNom(request.nom().trim());
            zone.setNiveauSurete(Enums.required(ZoneAeroport.Niveau.class, request.niveauSurete(), "Niveau de sûreté"));
            zone.setTerminal(trouver(terminalRepository, request.terminalId(), "Terminal"));
        }

        @Override
        protected ZoneResponse toResponse(ZoneAeroport entity) {
            return ZoneResponse.from(entity);
        }
    }

    /**
     * Badges. Number generated (BDG-NNNNNN); expiry after issue; an employee has at most one ACTIF badge;
     * a badge is issued only to an active employee.
     */
    @Service
    public static class BadgeService extends CrudService<BadgeAcces, BadgeRequest, BadgeResponse> {
        private final BadgeAccesRepository repository;
        private final EmployeRepository employeRepository;

        public BadgeService(BadgeAccesRepository repository, EmployeRepository employeRepository) {
            this.repository = repository;
            this.employeRepository = employeRepository;
        }

        @Override protected JpaRepository<BadgeAcces, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Badge"; }
        @Override protected BadgeAcces newEntity() { return new BadgeAcces(); }
        @Override protected Sort sort() { return Sort.by("numero"); }

        @Override
        protected void apply(BadgeRequest request, BadgeAcces badge) {
            if (!request.dateExpiration().isAfter(request.dateEmission())) {
                throw new BusinessRuleException("Le badge doit expirer après sa date d'émission.");
            }
            Employe employe = trouver(employeRepository, request.employeId(), "Employé");
            BadgeAcces.Statut statut = Enums.parse(BadgeAcces.Statut.class, request.statut(), "Statut");
            statut = statut != null ? statut : BadgeAcces.Statut.ACTIF;
            if (statut == BadgeAcces.Statut.ACTIF) {
                if (employe.getStatut() != Employe.Statut.ACTIF) {
                    throw new BusinessRuleException(employe.nomComplet() + " n'est pas actif : pas de badge actif.");
                }
                boolean autreActif = repository.findAll().stream()
                        .anyMatch(b -> Objects.equals(b.getEmploye().getId(), employe.getId())
                                && b.getStatut() == BadgeAcces.Statut.ACTIF && !Objects.equals(b.getId(), badge.getId()));
                if (autreActif) {
                    throw new BusinessRuleException(employe.nomComplet() + " a déjà un badge actif.");
                }
            }
            badge.setEmploye(employe);
            badge.setDateEmission(request.dateEmission());
            badge.setDateExpiration(request.dateExpiration());
            badge.setStatut(statut);
            if (badge.getNumero() == null) {
                String numero;
                do {
                    numero = "BDG-" + CodeGenerator.digits(6);
                } while (repository.findByNumero(numero).isPresent());
                badge.setNumero(numero);
            }
        }

        @Override
        protected BadgeResponse toResponse(BadgeAcces entity) {
            return BadgeResponse.from(entity);
        }
    }

    /**
     * Zone authorisations. One per badge and zone; the period stays inside the badge validity;
     * a CRITIQUE zone needs a valid security clearance (skill of category SURETE).
     */
    @Service
    public static class AutorisationService extends CrudService<AutorisationZone, AutorisationRequest, AutorisationResponse> {
        private final AutorisationZoneRepository repository;
        private final BadgeAccesRepository badgeRepository;
        private final ZoneAeroportRepository zoneRepository;
        private final EmployeCompetenceRepository employeCompetenceRepository;

        public AutorisationService(AutorisationZoneRepository repository, BadgeAccesRepository badgeRepository,
                                   ZoneAeroportRepository zoneRepository,
                                   EmployeCompetenceRepository employeCompetenceRepository) {
            this.repository = repository;
            this.badgeRepository = badgeRepository;
            this.zoneRepository = zoneRepository;
            this.employeCompetenceRepository = employeCompetenceRepository;
        }

        @Override protected JpaRepository<AutorisationZone, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Autorisation"; }
        @Override protected AutorisationZone newEntity() { return new AutorisationZone(); }

        @Override
        protected List<AutorisationZone> search(Map<String, String> filters) {
            Long badgeId = filterLong(filters, "badgeId");
            return repository.findAll(sort()).stream()
                    .filter(a -> badgeId == null || Objects.equals(a.getBadge().getId(), badgeId))
                    .toList();
        }

        @Override
        protected void apply(AutorisationRequest request, AutorisationZone autorisation) {
            BadgeAcces badge = trouver(badgeRepository, request.badgeId(), "Badge");
            ZoneAeroport zone = trouver(zoneRepository, request.zoneId(), "Zone");
            if (request.dateFin() != null && request.dateFin().isBefore(request.dateDebut())) {
                throw new BusinessRuleException("La fin de l'autorisation est avant son début.");
            }
            if (request.dateDebut().isBefore(badge.getDateEmission())
                    || (request.dateFin() != null && request.dateFin().isAfter(badge.getDateExpiration()))) {
                throw new BusinessRuleException("L'autorisation doit rester dans la validité du badge.");
            }
            repository.findByBadgeIdAndZoneId(badge.getId(), zone.getId())
                    .filter(autre -> !Objects.equals(autre.getId(), autorisation.getId()))
                    .ifPresent(autre -> {
                        throw new BusinessRuleException("Ce badge a déjà une autorisation pour " + zone.getNom() + ".");
                    });
            if (zone.getNiveauSurete() == ZoneAeroport.Niveau.CRITIQUE
                    && !habilitationSurete(employeCompetenceRepository, badge.getEmploye().getId(), request.dateDebut())) {
                throw new BusinessRuleException("La zone " + zone.getNom() + " est critique : "
                        + badge.getEmploye().nomComplet() + " n'a pas d'habilitation sûreté valide.");
            }
            autorisation.setBadge(badge);
            autorisation.setZone(zone);
            autorisation.setDateDebut(request.dateDebut());
            autorisation.setDateFin(request.dateFin());
        }

        @Override
        protected AutorisationResponse toResponse(AutorisationZone entity) {
            return AutorisationResponse.from(entity);
        }
    }

    /**
     * Badge reader (simulation): POST /api/rh/acces/controle. Every read is logged.
     * Access is refused when: unknown badge, badge not ACTIF or expired, no valid authorisation
     * for the zone, or CRITIQUE zone without a valid security clearance.
     */
    @Service
    @Transactional(readOnly = true)
    public static class ControleAccesService {
        private final BadgeAccesRepository badgeRepository;
        private final ZoneAeroportRepository zoneRepository;
        private final AutorisationZoneRepository autorisationRepository;
        private final EmployeCompetenceRepository employeCompetenceRepository;
        private final JournalAccesZoneRepository journalRepository;
        private final Clock clock;

        public ControleAccesService(BadgeAccesRepository badgeRepository, ZoneAeroportRepository zoneRepository,
                                    AutorisationZoneRepository autorisationRepository,
                                    EmployeCompetenceRepository employeCompetenceRepository,
                                    JournalAccesZoneRepository journalRepository, Clock clock) {
            this.badgeRepository = badgeRepository;
            this.zoneRepository = zoneRepository;
            this.autorisationRepository = autorisationRepository;
            this.employeCompetenceRepository = employeCompetenceRepository;
            this.journalRepository = journalRepository;
            this.clock = clock;
        }

        @Transactional
        public JournalAccesResponse controler(ControleAccesRequest request) {
            if (request.zoneId() == null && (request.zoneCode() == null || request.zoneCode().isBlank())) {
                throw new BusinessRuleException("Indiquez la zone (code ou identifiant).");
            }
            ZoneAeroport zone = (request.zoneId() != null ? zoneRepository.findById(request.zoneId())
                    : zoneRepository.findByCode(Textes.majuscules(request.zoneCode())))
                    .orElseThrow(() -> new ResourceNotFoundException("Zone introuvable"));
            JournalAccesZone.Sens sens = Enums.parse(JournalAccesZone.Sens.class, request.sens(), "Sens");
            String numero = Textes.majuscules(request.numeroBadge());
            LocalDateTime maintenant = LocalDateTime.now(clock);
            BadgeAcces badge = badgeRepository.findByNumero(numero).orElse(null);

            String refus = motifRefus(badge, zone, maintenant.toLocalDate());
            JournalAccesZone ligne = new JournalAccesZone();
            ligne.setBadge(badge);
            ligne.setNumeroBadge(numero);
            ligne.setZone(zone);
            ligne.setDateHeure(maintenant);
            ligne.setSens(sens != null ? sens : JournalAccesZone.Sens.ENTREE);
            ligne.setResultat(refus == null ? JournalAccesZone.Resultat.AUTORISE : JournalAccesZone.Resultat.REFUSE);
            ligne.setMotifRefus(refus);
            return JournalAccesResponse.from(journalRepository.save(ligne));
        }

        String motifRefus(BadgeAcces badge, ZoneAeroport zone, LocalDate jour) {
            if (badge == null) {
                return "Badge inconnu";
            }
            if (badge.getStatut() != BadgeAcces.Statut.ACTIF) {
                return "Badge " + badge.getStatut();
            }
            if (badge.getDateExpiration().isBefore(jour)) {
                return "Badge expiré";
            }
            if (zone.getNiveauSurete() == ZoneAeroport.Niveau.PUBLIC) {
                return null;
            }
            boolean autorise = autorisationRepository.findByBadgeIdAndZoneId(badge.getId(), zone.getId())
                    .map(a -> a.estValideLe(jour)).orElse(false);
            if (!autorise) {
                return "Aucune autorisation pour cette zone";
            }
            if (zone.getNiveauSurete() == ZoneAeroport.Niveau.CRITIQUE
                    && !habilitationSurete(employeCompetenceRepository, badge.getEmploye().getId(), jour)) {
                return "Habilitation sûreté expirée";
            }
            return null;
        }

        /** Filters: ?resultat=REFUSE, ?zoneId=. */
        public List<JournalAccesResponse> journal(Map<String, String> filters) {
            String resultat = filters.get("resultat");
            String zoneId = filters.get("zoneId");
            return journalRepository.findAll(Sort.by(Sort.Direction.DESC, "dateHeure")).stream()
                    .filter(j -> resultat == null || resultat.isBlank() || j.getResultat().name().equals(resultat))
                    .filter(j -> zoneId == null || zoneId.isBlank() || j.getZone().getId().toString().equals(zoneId))
                    .map(JournalAccesResponse::from)
                    .toList();
        }
    }

    /** GET /api/rh/tableau-de-bord */
    @Service
    @Transactional(readOnly = true)
    public static class RhDashboardService {
        private final EmployeRepository employeRepository;
        private final PointageRepository pointageRepository;
        private final DemandeCongeRepository congeRepository;
        private final EmployeCompetenceRepository employeCompetenceRepository;
        private final BadgeAccesRepository badgeRepository;
        private final Clock clock;

        public RhDashboardService(EmployeRepository employeRepository, PointageRepository pointageRepository,
                                  DemandeCongeRepository congeRepository,
                                  EmployeCompetenceRepository employeCompetenceRepository,
                                  BadgeAccesRepository badgeRepository, Clock clock) {
            this.employeRepository = employeRepository;
            this.pointageRepository = pointageRepository;
            this.congeRepository = congeRepository;
            this.employeCompetenceRepository = employeCompetenceRepository;
            this.badgeRepository = badgeRepository;
            this.clock = clock;
        }

        public List<Indicateur> indicateurs() {
            LocalDate aujourdhui = LocalDate.now(clock);
            LocalDate dans30Jours = aujourdhui.plusDays(30);
            long effectif = employeRepository.findAll().stream().filter(e -> e.getStatut() == Employe.Statut.ACTIF).count();
            long presents = pointageRepository.findAll().stream()
                    .filter(p -> p.getDateJour().equals(aujourdhui) && p.getHeureSortie() == null).count();
            List<DemandeConge> conges = congeRepository.findAll();
            long enAttente = conges.stream().filter(c -> c.getStatut() == DemandeConge.Statut.EN_ATTENTE).count();
            long enConge = conges.stream()
                    .filter(c -> c.getStatut() == DemandeConge.Statut.APPROUVEE && c.couvre(aujourdhui)).count();
            long habilitations = employeCompetenceRepository.findAll().stream()
                    .filter(ec -> ec.getDateExpiration() != null && !ec.getDateExpiration().isAfter(dans30Jours)).count();
            long badges = badgeRepository.findAll().stream()
                    .filter(b -> b.getStatut() == BadgeAcces.Statut.ACTIF && !b.getDateExpiration().isAfter(dans30Jours))
                    .count();
            return List.of(
                    Indicateur.of("Effectif actif", effectif, "employés", "info"),
                    Indicateur.of("Présents", presents, "pointés aujourd'hui", "success"),
                    Indicateur.of("En congé", enConge, "aujourd'hui", "neutral"),
                    Indicateur.of("Congés à traiter", enAttente, "demandes en attente", enAttente > 0 ? "warning" : "success"),
                    Indicateur.of("Habilitations", habilitations, "expirées ou expirant sous 30 jours",
                            habilitations > 0 ? "danger" : "success"),
                    Indicateur.of("Badges à renouveler", badges, "expirant sous 30 jours", badges > 0 ? "warning" : "success"));
        }
    }
}
