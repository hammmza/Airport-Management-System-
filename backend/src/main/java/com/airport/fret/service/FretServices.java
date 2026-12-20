package com.airport.fret.service;

import com.airport.common.crud.ChangementStatutRequest;
import com.airport.common.crud.CrudService;
import com.airport.common.crud.Indicateur;
import com.airport.common.exception.BusinessRuleException;
import com.airport.common.util.CurrentUser;
import com.airport.common.util.Enums;
import com.airport.common.util.Textes;
import com.airport.communication.entity.NotificationAms;
import com.airport.communication.service.CommunicationServices.NotificationService;
import com.airport.fret.dto.FretDto.ExpeditionRequest;
import com.airport.fret.dto.FretDto.ExpeditionResponse;
import com.airport.fret.dto.FretDto.HistoriqueResponse;
import com.airport.fret.dto.FretDto.StatutRequest;
import com.airport.fret.dto.FretDto.TacheRequest;
import com.airport.fret.dto.FretDto.TacheResponse;
import com.airport.fret.entity.ExpeditionFret;
import com.airport.fret.entity.HistoriqueFret;
import com.airport.fret.entity.TacheFret;
import com.airport.fret.repository.ExpeditionFretRepository;
import com.airport.fret.repository.HistoriqueFretRepository;
import com.airport.fret.repository.TacheFretRepository;
import com.airport.operations.entity.CompagnieAerienne;
import com.airport.operations.entity.StatutVol;
import com.airport.operations.entity.Vol;
import com.airport.operations.repository.CompagnieAerienneRepository;
import com.airport.operations.repository.VolRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Freight: shipments (life cycle + history), their tasks, dashboard. */
public final class FretServices {

    private FretServices() {
    }

    /**
     * Shipments. Rules:
     *  - unique air waybill number; dangerous goods need a dangerous-goods declaration;
     *  - the flight, when given, belongs to the shipment's airline;
     *  - created RECUE with two tasks to do (security check, weighing);
     *  - status changes follow ExpeditionFret.Statut and are written in historique_fret;
     *  - CONTROLEE only once the security-check task is done; CHARGEE only on a flight that has
     *    not left; BLOQUEE needs a reason and notifies the freight agents;
     *  - only a shipment not yet loaded can be modified.
     */
    @Service
    public static class ExpeditionService extends CrudService<ExpeditionFret, ExpeditionRequest, ExpeditionResponse> {

        private static final EnumSet<ExpeditionFret.Statut> MODIFIABLE =
                EnumSet.of(ExpeditionFret.Statut.RECUE, ExpeditionFret.Statut.CONTROLEE, ExpeditionFret.Statut.BLOQUEE);

        private final ExpeditionFretRepository repository;
        private final CompagnieAerienneRepository compagnieRepository;
        private final VolRepository volRepository;
        private final HistoriqueFretRepository historiqueRepository;
        private final TacheFretRepository tacheRepository;
        private final NotificationService notificationService;
        private final Clock clock;

        public ExpeditionService(ExpeditionFretRepository repository, CompagnieAerienneRepository compagnieRepository,
                                 VolRepository volRepository, HistoriqueFretRepository historiqueRepository,
                                 TacheFretRepository tacheRepository, NotificationService notificationService,
                                 Clock clock) {
            this.repository = repository;
            this.compagnieRepository = compagnieRepository;
            this.volRepository = volRepository;
            this.historiqueRepository = historiqueRepository;
            this.tacheRepository = tacheRepository;
            this.notificationService = notificationService;
            this.clock = clock;
        }

        @Override protected JpaRepository<ExpeditionFret, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Expédition"; }
        @Override protected ExpeditionFret newEntity() { return new ExpeditionFret(); }
        @Override protected Sort sort() { return Sort.by(Sort.Direction.DESC, "dateReception"); }

        @Override
        protected List<ExpeditionFret> search(Map<String, String> filters) {
            String statut = filter(filters, "statut");
            String nature = filter(filters, "nature");
            return repository.findAll(sort()).stream()
                    .filter(e -> statut == null || e.getStatut().name().equals(statut))
                    .filter(e -> nature == null || e.getNature().name().equals(nature))
                    .toList();
        }

        @Override
        protected void apply(ExpeditionRequest request, ExpeditionFret expedition) {
            if (expedition.getId() != null && !MODIFIABLE.contains(expedition.getStatut())) {
                throw new BusinessRuleException("Une expédition chargée ne se modifie plus.");
            }
            ExpeditionFret.Nature nature = Enums.required(ExpeditionFret.Nature.class, request.nature(), "Nature");
            boolean declaration = Boolean.TRUE.equals(request.declarationDangereuse());
            if (nature == ExpeditionFret.Nature.DANGEREUX && !declaration) {
                throw new BusinessRuleException("Une marchandise dangereuse exige une déclaration (DGD).");
            }
            String lta = request.numeroLta().trim();
            if (!lta.equals(expedition.getNumeroLta()) && repository.existsByNumeroLta(lta)) {
                throw new BusinessRuleException("La LTA " + lta + " existe déjà.");
            }
            CompagnieAerienne compagnie = trouver(compagnieRepository, request.compagnieId(), "Compagnie");
            Vol vol = trouver(volRepository, request.volId(), "Vol");
            if (vol != null && !Objects.equals(vol.getCompagnie().getId(), compagnie.getId())) {
                throw new BusinessRuleException("Le vol " + vol.getNumeroVol() + " n'est pas opéré par " + compagnie.getNom() + ".");
            }
            expedition.setNumeroLta(lta);
            expedition.setCompagnie(compagnie);
            expedition.setVol(vol);
            expedition.setExpediteur(request.expediteur().trim());
            expedition.setDestinataire(request.destinataire().trim());
            expedition.setOrigine(request.origine().trim());
            expedition.setDestination(request.destination().trim());
            expedition.setNature(nature);
            expedition.setNombreColis(request.nombreColis());
            expedition.setPoidsKg(request.poidsKg());
            expedition.setVolumeM3(request.volumeM3());
            expedition.setDeclarationDangereuse(declaration);
            expedition.setCommentaire(Textes.nettoyer(request.commentaire()));
            if (expedition.getDateReception() == null) {
                expedition.setDateReception(LocalDateTime.now(clock));
            }
        }

        @Override
        @Transactional
        public ExpeditionResponse create(ExpeditionRequest request) {
            ExpeditionResponse creee = super.create(request);
            ExpeditionFret expedition = findEntity(creee.id());
            historiser(expedition, null, ExpeditionFret.Statut.RECUE, "Magasin fret", "Réception au magasin");
            for (TacheFret.Type type : List.of(TacheFret.Type.CONTROLE_SURETE, TacheFret.Type.PESEE)) {
                TacheFret tache = new TacheFret();
                tache.setExpedition(expedition);
                tache.setTypeTache(type);
                tache.setEcheance(expedition.getDateReception().plusHours(4));
                tacheRepository.save(tache);
            }
            return creee;
        }

        /** POST /api/fret/expeditions/{id}/statut */
        @Transactional
        public ExpeditionResponse changerStatut(Long id, StatutRequest request) {
            ExpeditionFret expedition = findEntity(id);
            ExpeditionFret.Statut nouveau = Enums.required(ExpeditionFret.Statut.class, request.statut(), "Statut");
            ExpeditionFret.Statut ancien = expedition.getStatut();
            if (!ancien.peutPasserA(nouveau)) {
                throw new BusinessRuleException("Changement impossible : " + ancien + " → " + nouveau + ".");
            }
            String commentaire = Textes.nettoyer(request.commentaire());
            switch (nouveau) {
                case CONTROLEE -> {
                    boolean controleFait = tacheRepository.findByExpeditionId(id).stream()
                            .anyMatch(t -> t.getTypeTache() == TacheFret.Type.CONTROLE_SURETE
                                    && t.getStatut() == TacheFret.Statut.FAITE);
                    if (!controleFait) {
                        throw new BusinessRuleException("Le contrôle de sûreté de cette expédition n'est pas encore fait.");
                    }
                }
                case CHARGEE -> {
                    Vol vol = expedition.getVol();
                    if (vol == null) {
                        throw new BusinessRuleException("Affectez un vol à l'expédition avant de la charger.");
                    }
                    if (EnumSet.of(StatutVol.PARTI, StatutVol.ARRIVE, StatutVol.ANNULE).contains(vol.getStatut())) {
                        throw new BusinessRuleException("Le vol " + vol.getNumeroVol() + " est " + vol.getStatut()
                                + " : chargement impossible.");
                    }
                }
                case BLOQUEE -> {
                    if (commentaire == null) {
                        throw new BusinessRuleException("Indiquez pourquoi l'expédition est bloquée.");
                    }
                    notificationService.notifier("Expédition bloquée : " + expedition.getNumeroLta(), commentaire,
                            NotificationAms.Categorie.FRET, "AGENT_FRET");
                }
                default -> {
                    // no extra rule
                }
            }
            expedition.setStatut(nouveau);
            historiser(expedition, ancien, nouveau, Textes.nettoyer(request.lieu()), commentaire);
            return toResponse(expedition);
        }

        public List<HistoriqueResponse> historique(Long expeditionId) {
            List<HistoriqueFret> lignes = expeditionId != null
                    ? historiqueRepository.findByExpeditionIdOrderByDateHeureDesc(expeditionId)
                    : historiqueRepository.findAll(Sort.by(Sort.Direction.DESC, "dateHeure"));
            return lignes.stream().map(HistoriqueResponse::from).toList();
        }

        private void historiser(ExpeditionFret expedition, ExpeditionFret.Statut ancien, ExpeditionFret.Statut nouveau,
                                String lieu, String commentaire) {
            HistoriqueFret ligne = new HistoriqueFret();
            ligne.setExpedition(expedition);
            ligne.setAncienStatut(ancien);
            ligne.setNouveauStatut(nouveau);
            ligne.setDateHeure(LocalDateTime.now(clock));
            ligne.setLieu(lieu);
            ligne.setCommentaire(commentaire);
            ligne.setAuteur(CurrentUser.email());
            historiqueRepository.save(ligne);
        }

        @Override
        protected ExpeditionResponse toResponse(ExpeditionFret entity) {
            return ExpeditionResponse.from(entity);
        }
    }

    /** Freight tasks. Status: A_FAIRE -> EN_COURS -> FAITE (a done task stays done). */
    @Service
    public static class TacheFretService extends CrudService<TacheFret, TacheRequest, TacheResponse> {
        private final TacheFretRepository repository;
        private final ExpeditionFretRepository expeditionRepository;

        public TacheFretService(TacheFretRepository repository, ExpeditionFretRepository expeditionRepository) {
            this.repository = repository;
            this.expeditionRepository = expeditionRepository;
        }

        @Override protected JpaRepository<TacheFret, Long> repository() { return repository; }
        @Override protected String resourceName() { return "Tâche de fret"; }
        @Override protected TacheFret newEntity() { return new TacheFret(); }
        @Override protected Sort sort() { return Sort.by("echeance"); }

        @Override
        protected List<TacheFret> search(Map<String, String> filters) {
            Long expeditionId = filterLong(filters, "expeditionId");
            String statut = filter(filters, "statut");
            return repository.findAll(sort()).stream()
                    .filter(t -> expeditionId == null || Objects.equals(t.getExpedition().getId(), expeditionId))
                    .filter(t -> statut == null || t.getStatut().name().equals(statut))
                    .toList();
        }

        @Override
        protected void apply(TacheRequest request, TacheFret tache) {
            if (tache.getStatut() == TacheFret.Statut.FAITE) {
                throw new BusinessRuleException("Une tâche faite ne se modifie plus.");
            }
            tache.setExpedition(trouver(expeditionRepository, request.expeditionId(), "Expédition"));
            tache.setTypeTache(Enums.required(TacheFret.Type.class, request.typeTache(), "Type de tâche"));
            tache.setAssigneA(Textes.nettoyer(request.assigneA()));
            tache.setEcheance(request.echeance());
            tache.setCommentaire(Textes.nettoyer(request.commentaire()));
        }

        /** POST /api/fret/taches/{id}/statut */
        @Transactional
        public TacheResponse changerStatut(Long id, ChangementStatutRequest request) {
            TacheFret tache = findEntity(id);
            TacheFret.Statut nouveau = Enums.required(TacheFret.Statut.class, request.statut(), "Statut");
            boolean permis = switch (tache.getStatut()) {
                case A_FAIRE -> nouveau == TacheFret.Statut.EN_COURS || nouveau == TacheFret.Statut.FAITE;
                case EN_COURS -> nouveau == TacheFret.Statut.FAITE;
                case FAITE -> false;
            };
            if (!permis) {
                throw new BusinessRuleException("Changement impossible : " + tache.getStatut() + " → " + nouveau + ".");
            }
            tache.setStatut(nouveau);
            if (request.commentaire() != null && !request.commentaire().isBlank()) {
                tache.setCommentaire(request.commentaire().trim());
            }
            return toResponse(tache);
        }

        @Override
        protected TacheResponse toResponse(TacheFret entity) {
            return TacheResponse.from(entity);
        }
    }

    /** GET /api/fret/tableau-de-bord */
    @Service
    @Transactional(readOnly = true)
    public static class FretDashboardService {
        private final ExpeditionFretRepository expeditionRepository;
        private final TacheFretRepository tacheRepository;
        private final Clock clock;

        public FretDashboardService(ExpeditionFretRepository expeditionRepository, TacheFretRepository tacheRepository,
                                    Clock clock) {
            this.expeditionRepository = expeditionRepository;
            this.tacheRepository = tacheRepository;
            this.clock = clock;
        }

        public List<Indicateur> indicateurs() {
            List<ExpeditionFret> expeditions = expeditionRepository.findAll();
            LocalDate aujourdhui = LocalDate.now(clock);
            long enCours = expeditions.stream().filter(e -> e.getStatut() != ExpeditionFret.Statut.LIVREE).count();
            long bloquees = expeditions.stream().filter(e -> e.getStatut() == ExpeditionFret.Statut.BLOQUEE).count();
            BigDecimal poidsDuJour = expeditions.stream()
                    .filter(e -> e.getDateReception().toLocalDate().equals(aujourdhui))
                    .map(ExpeditionFret::getPoidsKg).reduce(BigDecimal.ZERO, BigDecimal::add);
            long dangereux = expeditions.stream().filter(e -> e.getNature() == ExpeditionFret.Nature.DANGEREUX
                    && e.getStatut() != ExpeditionFret.Statut.LIVREE).count();
            long tachesAFaire = tacheRepository.findAll().stream()
                    .filter(t -> t.getStatut() != TacheFret.Statut.FAITE).count();
            return List.of(
                    Indicateur.of("Expéditions en cours", enCours, "non livrées", "info"),
                    Indicateur.of("Expéditions bloquées", bloquees, "à traiter", bloquees > 0 ? "danger" : "success"),
                    Indicateur.of("Reçu aujourd'hui", poidsDuJour.stripTrailingZeros().toPlainString() + " kg",
                            "poids réceptionné", "neutral"),
                    Indicateur.of("Marchandises dangereuses", dangereux, "en cours", dangereux > 0 ? "warning" : "neutral"),
                    Indicateur.of("Tâches à faire", tachesAFaire, "contrôles, pesées, douane…",
                            tachesAFaire > 0 ? "warning" : "success"));
        }
    }
}
