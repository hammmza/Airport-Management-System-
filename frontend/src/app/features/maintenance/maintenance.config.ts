import { CrudConfig, enumOptions, Row } from '../../shared/crud/crud.model';

/**
 * Screens of the "Maintenance et incidents" module:
 *  - maintenance (/api/maintenance, MAINTENANCE_GERER to write);
 *  - incidents (/api/incidents, INCIDENTS_GERER to handle);
 *  - "Signaler un incident" (INCIDENTS_DECLARER): declare and follow one's own declarations.
 */

const W_MAINT = 'MAINTENANCE_GERER' as const;
const W_INC = 'INCIDENTS_GERER' as const;

const TYPE_EQUIPEMENT = {
  BALISAGE: 'Balisage',
  PASSERELLE: 'Passerelle',
  TAPIS_BAGAGE: 'Tapis bagages',
  ESCALIER_MECANIQUE: 'Escalier mécanique',
  ASCENSEUR: 'Ascenseur',
  CLIMATISATION: 'Climatisation',
  ELECTRIQUE: 'Électrique',
  INFORMATIQUE: 'Informatique',
  SURETE: 'Sûreté',
  INCENDIE: 'Incendie',
  AUTRE: 'Autre',
};
const CRITICITE = { BASSE: 'Basse', MOYENNE: 'Moyenne', HAUTE: 'Haute', CRITIQUE: 'Critique' };
const CRITICITE_BADGE = {
  BASSE: 'badge-neutral',
  MOYENNE: 'badge-info',
  HAUTE: 'badge-warning',
  CRITIQUE: 'badge-danger',
};
const STATUT_EQUIPEMENT = {
  EN_SERVICE: 'En service',
  EN_PANNE: 'En panne',
  EN_MAINTENANCE: 'En maintenance',
  HORS_SERVICE: 'Hors service',
};
const STATUT_EQUIPEMENT_BADGE = {
  EN_SERVICE: 'badge-success',
  EN_PANNE: 'badge-danger',
  EN_MAINTENANCE: 'badge-warning',
  HORS_SERVICE: 'badge-neutral',
};
const GRAVITE = { MINEURE: 'Mineure', MAJEURE: 'Majeure', CRITIQUE: 'Critique' };
const GRAVITE_BADGE = { MINEURE: 'badge-neutral', MAJEURE: 'badge-warning', CRITIQUE: 'badge-danger' };
const STATUT_INCIDENT = {
  DECLARE: 'Déclaré',
  EN_COURS: 'En cours',
  RESOLU: 'Résolu',
  CLOS: 'Clos',
  ANNULE: 'Annulé',
};
const STATUT_INCIDENT_BADGE = {
  DECLARE: 'badge-warning',
  EN_COURS: 'badge-info',
  RESOLU: 'badge-success',
  CLOS: 'badge-neutral',
  ANNULE: 'badge-neutral',
};
const TYPE_ACTION_INCIDENT = {
  DECLARATION: 'Déclaration',
  PRISE_EN_CHARGE: 'Prise en charge',
  COMMENTAIRE: 'Commentaire',
  RESOLUTION: 'Résolution',
  CLOTURE: 'Clôture',
  REOUVERTURE: 'Réouverture',
  ANNULATION: 'Annulation',
};
const TYPE_ORDRE = { CORRECTIF: 'Correctif', PREVENTIF: 'Préventif' };
const PRIORITE = { BASSE: 'Basse', NORMALE: 'Normale', HAUTE: 'Haute', URGENTE: 'Urgente' };
const PRIORITE_BADGE = {
  BASSE: 'badge-neutral',
  NORMALE: 'badge-info',
  HAUTE: 'badge-warning',
  URGENTE: 'badge-danger',
};
const STATUT_ORDRE = {
  OUVERT: 'Ouvert',
  PLANIFIE: 'Planifié',
  EN_COURS: 'En cours',
  TERMINE: 'Terminé',
  ANNULE: 'Annulé',
};
const STATUT_ORDRE_BADGE = {
  OUVERT: 'badge-warning',
  PLANIFIE: 'badge-info',
  EN_COURS: 'badge-info',
  TERMINE: 'badge-success',
  ANNULE: 'badge-neutral',
};
const TYPE_INSPECTION = {
  PISTE: 'Piste',
  TERMINAL: 'Terminal',
  SURETE: 'Sûreté',
  INCENDIE: 'Incendie',
  ENVIRONNEMENT: 'Environnement',
};
const STATUT_INSPECTION = { PLANIFIEE: 'Planifiée', REALISEE: 'Réalisée', CLOTUREE: 'Clôturée' };
const STATUT_INSPECTION_BADGE = {
  PLANIFIEE: 'badge-info',
  REALISEE: 'badge-warning',
  CLOTUREE: 'badge-success',
};
const STATUT_ACTION = {
  A_FAIRE: 'À faire',
  EN_COURS: 'En cours',
  REALISEE: 'Réalisée',
  VERIFIEE: 'Vérifiée',
};
const STATUT_ACTION_BADGE = {
  A_FAIRE: 'badge-warning',
  EN_COURS: 'badge-info',
  REALISEE: 'badge-success',
  VERIFIEE: 'badge-success',
};
const TYPE_EXERCICE = {
  INCENDIE: 'Incendie',
  EVACUATION: 'Évacuation',
  CRASH_AVION: 'Crash avion',
  ALERTE_BOMBE: 'Alerte à la bombe',
  SANITAIRE: 'Sanitaire',
  AUTRE: 'Autre',
};
const STATUT_EXERCICE = { PLANIFIE: 'Planifié', REALISE: 'Réalisé', ANNULE: 'Annulé' };
const STATUT_EXERCICE_BADGE = {
  PLANIFIE: 'badge-info',
  REALISE: 'badge-success',
  ANNULE: 'badge-neutral',
};

const equipementLabel = (e: Row) => `${e['code']} — ${e['nom']}`;
const personneLabel = (p: Row) => `${p['nomComplet']} (${p['departementNom']})`;
const TERMINAL_FIELD = {
  key: 'terminalId',
  label: 'Terminal',
  type: 'select' as const,
  optionsUrl: '/operations/terminaux',
};

// ===================== equipment and preventive maintenance =====================

export const EQUIPEMENTS: CrudConfig = {
  title: 'Inventaire des équipements',
  subtitle:
    'Le statut suit les incidents et les ordres de travail ; un équipement avec un historique se met hors service.',
  endpoint: '/maintenance/equipements',
  entityLabel: 'équipement',
  writePermission: W_MAINT,
  dashboardEndpoint: '/maintenance/tableau-de-bord',
  searchPlaceholder: 'Code, nom, localisation…',
  columns: [
    { key: 'code', label: 'Code', strong: true },
    { key: 'nom', label: 'Équipement' },
    { key: 'typeEquipement', label: 'Type', labels: TYPE_EQUIPEMENT },
    { key: 'localisation', label: 'Localisation' },
    {
      key: 'criticite',
      label: 'Criticité',
      format: 'badge',
      labels: CRITICITE,
      badges: CRITICITE_BADGE,
    },
    { key: 'dateDerniereMaintenance', label: 'Dernière maintenance', format: 'date' },
    {
      key: 'statut',
      label: 'Statut',
      format: 'badge',
      labels: STATUT_EQUIPEMENT,
      badges: STATUT_EQUIPEMENT_BADGE,
    },
  ],
  filters: [
    { key: 'statut', label: 'Statut', options: enumOptions(STATUT_EQUIPEMENT) },
    { key: 'typeEquipement', label: 'Type', options: enumOptions(TYPE_EQUIPEMENT) },
    { key: 'terminalId', label: 'Terminal', optionsUrl: '/operations/terminaux' },
  ],
  links: [
    {
      label: 'Ordres',
      route: () => '/maintenance/ordres/liste',
      queryParams: (r) => ({ equipementId: r.id }),
    },
  ],
  fields: [
    { key: 'code', label: 'Code', type: 'text', required: true, maxLength: 20 },
    { key: 'nom', label: 'Nom', type: 'text', required: true, maxLength: 120 },
    {
      key: 'typeEquipement',
      label: 'Type',
      type: 'select',
      required: true,
      options: enumOptions(TYPE_EQUIPEMENT),
    },
    TERMINAL_FIELD,
    { key: 'localisation', label: 'Localisation', type: 'text', maxLength: 150 },
    { key: 'numeroSerie', label: 'Numéro de série', type: 'text', maxLength: 60 },
    { key: 'fabricant', label: 'Fabricant', type: 'text', maxLength: 100 },
    { key: 'dateMiseService', label: 'Mise en service', type: 'date' },
    {
      key: 'criticite',
      label: 'Criticité',
      type: 'select',
      required: true,
      options: enumOptions(CRITICITE),
    },
    {
      key: 'statut',
      label: 'Statut',
      type: 'select',
      required: true,
      default: 'EN_SERVICE',
      options: enumOptions(STATUT_EQUIPEMENT),
    },
  ],
};

export const PLANS: CrudConfig = {
  title: 'Maintenance préventive',
  subtitle:
    'Prochaine échéance = dernière exécution + fréquence ; « Générer » crée les ordres des plans dus sous 7 jours.',
  endpoint: '/maintenance/plans',
  entityLabel: 'plan',
  writePermission: W_MAINT,
  columns: [
    { key: 'equipementCode', label: 'Équipement', strong: true },
    { key: 'libelle', label: 'Opération' },
    { key: 'frequenceJours', label: 'Tous les (jours)', format: 'number' },
    { key: 'derniereExecution', label: 'Dernière', format: 'date' },
    { key: 'prochaineEcheance', label: 'Prochaine', format: 'date' },
    { key: 'enRetard', label: 'En retard', format: 'bool' },
    { key: 'actif', label: 'Actif', format: 'bool' },
  ],
  filters: [
    { key: 'enRetard', label: 'Échéance', options: [{ value: 'true', label: 'En retard' }] },
    {
      key: 'equipementId',
      label: 'Équipement',
      optionsUrl: '/maintenance/equipements',
      optionLabel: equipementLabel,
    },
  ],
  actions: [
    {
      label: 'Générer les ordres dus',
      icon: 'refresh-cw',
      path: () => 'generation',
      visible: (r) => !!r['enRetard'],
      confirm: 'Créer les ordres préventifs de tous les plans dus sous 7 jours ?',
      success: 'Ordres préventifs créés',
    },
  ],
  fields: [
    {
      key: 'equipementId',
      label: 'Équipement',
      type: 'select',
      required: true,
      optionsUrl: '/maintenance/equipements',
      optionLabel: equipementLabel,
    },
    { key: 'libelle', label: 'Opération', type: 'text', required: true, maxLength: 150 },
    { key: 'frequenceJours', label: 'Fréquence (jours)', type: 'number', required: true, min: 1 },
    { key: 'dureeEstimeeHeures', label: 'Durée estimée (h)', type: 'number', min: 0.1, step: 0.5 },
    { key: 'derniereExecution', label: 'Dernière exécution', type: 'date' },
    {
      key: 'prochaineEcheance',
      label: 'Prochaine échéance',
      type: 'date',
      hint: 'Vide = calculée.',
    },
    { key: 'actif', label: 'Plan actif', type: 'checkbox', default: true },
  ],
};

// ===================== work orders, interventions, parts =====================

export const ORDRES: CrudConfig = {
  title: 'Ordres de travail',
  subtitle:
    'En cours : l’équipement passe en maintenance ; terminé : il revient en service (interventions terminées).',
  endpoint: '/maintenance/ordres',
  entityLabel: 'ordre de travail',
  writePermission: W_MAINT,
  searchPlaceholder: 'Numéro, équipement, technicien…',
  canEdit: (r) => ['OUVERT', 'PLANIFIE', 'EN_COURS'].includes(String(r['statut'])),
  canDelete: (r) => r['statut'] === 'OUVERT',
  columns: [
    { key: 'numero', label: 'Numéro', strong: true },
    { key: 'equipementNom', label: 'Équipement' },
    { key: 'typeOrdre', label: 'Type', labels: TYPE_ORDRE },
    {
      key: 'priorite',
      label: 'Priorité',
      format: 'badge',
      labels: PRIORITE,
      badges: PRIORITE_BADGE,
    },
    { key: 'technicienNom', label: 'Technicien' },
    { key: 'datePrevue', label: 'Prévu le', format: 'date' },
    { key: 'incidentReference', label: 'Incident' },
    {
      key: 'statut',
      label: 'Statut',
      format: 'badge',
      labels: STATUT_ORDRE,
      badges: STATUT_ORDRE_BADGE,
    },
  ],
  filters: [
    { key: 'statut', label: 'Statut', options: enumOptions(STATUT_ORDRE) },
    { key: 'typeOrdre', label: 'Type', options: enumOptions(TYPE_ORDRE) },
    {
      key: 'technicienId',
      label: 'Technicien',
      optionsUrl: '/maintenance/personnel',
      optionLabel: personneLabel,
    },
    {
      key: 'equipementId',
      label: 'Équipement',
      optionsUrl: '/maintenance/equipements',
      optionLabel: equipementLabel,
    },
  ],
  links: [
    {
      label: 'Interventions',
      route: () => '/maintenance/ordres/interventions',
      queryParams: (r) => ({ ordreId: r.id }),
    },
  ],
  actions: [
    {
      label: 'Statut',
      path: (r) => `${r.id}/statut`,
      visible: (r) => ['OUVERT', 'PLANIFIE', 'EN_COURS'].includes(String(r['statut'])),
      fields: [
        {
          key: 'statut',
          label: 'Nouveau statut',
          type: 'select',
          required: true,
          options: enumOptions(STATUT_ORDRE),
        },
        {
          key: 'commentaire',
          label: 'Commentaire',
          type: 'text',
          maxLength: 300,
          hint: 'Obligatoire pour annuler.',
        },
      ],
      success: 'Ordre mis à jour',
    },
  ],
  fields: [
    {
      key: 'equipementId',
      label: 'Équipement',
      type: 'select',
      required: true,
      optionsUrl: '/maintenance/equipements',
      optionLabel: equipementLabel,
    },
    {
      key: 'typeOrdre',
      label: 'Type',
      type: 'select',
      required: true,
      default: 'CORRECTIF',
      options: enumOptions(TYPE_ORDRE),
    },
    {
      key: 'priorite',
      label: 'Priorité',
      type: 'select',
      required: true,
      default: 'NORMALE',
      options: enumOptions(PRIORITE),
    },
    {
      key: 'incidentId',
      label: 'Incident',
      type: 'select',
      optionsUrl: '/incidents',
      optionLabel: (i) => `${i['reference']} — ${i['titre']}`,
      hint: 'Pour un ordre correctif.',
    },
    {
      key: 'planId',
      label: 'Plan préventif',
      type: 'select',
      optionsUrl: '/maintenance/plans',
      optionLabel: (p) => `${p['equipementCode']} — ${p['libelle']}`,
      hint: 'Obligatoire pour un ordre préventif.',
    },
    { key: 'description', label: 'Travaux', type: 'textarea', required: true, maxLength: 500 },
    {
      key: 'technicienId',
      label: 'Technicien',
      type: 'select',
      optionsUrl: '/maintenance/personnel',
      optionLabel: personneLabel,
    },
    { key: 'datePrevue', label: 'Date prévue', type: 'date' },
  ],
};

export const INTERVENTIONS: CrudConfig = {
  title: 'Interventions',
  subtitle:
    'Un technicien n’intervient pas à deux endroits à la fois ; la première intervention démarre l’ordre.',
  endpoint: '/maintenance/interventions',
  entityLabel: 'intervention',
  writePermission: W_MAINT,
  columns: [
    { key: 'ordreNumero', label: 'Ordre', strong: true },
    { key: 'equipementNom', label: 'Équipement' },
    { key: 'technicienNom', label: 'Technicien' },
    { key: 'dateDebut', label: 'Début', format: 'datetime' },
    { key: 'dateFin', label: 'Fin', format: 'datetime' },
    { key: 'dureeMinutes', label: 'Durée (min)', format: 'number' },
    { key: 'compteRendu', label: 'Compte rendu' },
  ],
  filters: [
    {
      key: 'ordreId',
      label: 'Ordre',
      optionsUrl: '/maintenance/ordres',
      optionLabel: (o) => `${o['numero']} — ${o['equipementNom']}`,
    },
    {
      key: 'technicienId',
      label: 'Technicien',
      optionsUrl: '/maintenance/personnel',
      optionLabel: personneLabel,
    },
  ],
  links: [
    {
      label: 'Pièces',
      route: () => '/maintenance/ordres/pieces',
      queryParams: (r) => ({ interventionId: r.id }),
    },
  ],
  fields: [
    {
      key: 'ordreId',
      label: 'Ordre de travail',
      type: 'select',
      required: true,
      optionsUrl: '/maintenance/ordres?ouverts=true',
      optionLabel: (o) => `${o['numero']} — ${o['equipementNom']}`,
    },
    {
      key: 'technicienId',
      label: 'Technicien',
      type: 'select',
      required: true,
      optionsUrl: '/maintenance/personnel',
      optionLabel: personneLabel,
    },
    { key: 'dateDebut', label: 'Début', type: 'datetime', required: true },
    { key: 'dateFin', label: 'Fin', type: 'datetime', hint: 'Vide = intervention en cours.' },
    { key: 'compteRendu', label: 'Compte rendu', type: 'textarea', maxLength: 1000 },
  ],
};

export const PIECES: CrudConfig = {
  title: 'Pièces utilisées',
  subtitle: 'Chaque pièce sort du stock (mouvement de sortie) ; refusée si l’entrepôt n’en a pas assez.',
  endpoint: '/maintenance/pieces',
  entityLabel: 'pièce',
  writePermission: W_MAINT,
  canEdit: false,
  canDelete: false,
  columns: [
    { key: 'ordreNumero', label: 'Ordre', strong: true },
    { key: 'articleReference', label: 'Référence' },
    { key: 'articleDesignation', label: 'Article' },
    { key: 'entrepotCode', label: 'Entrepôt' },
    { key: 'quantite', label: 'Quantité', format: 'number' },
  ],
  filters: [
    {
      key: 'interventionId',
      label: 'Intervention',
      optionsUrl: '/maintenance/interventions',
      optionLabel: (i) => `${i['ordreNumero']} — ${i['technicienNom']}`,
    },
  ],
  fields: [
    {
      key: 'interventionId',
      label: 'Intervention',
      type: 'select',
      required: true,
      optionsUrl: '/maintenance/interventions',
      optionLabel: (i) =>
        `${i['ordreNumero']} — ${i['technicienNom']} (${String(i['dateDebut']).slice(0, 10)})`,
    },
    {
      key: 'articleId',
      label: 'Article',
      type: 'select',
      required: true,
      optionsUrl: '/stocks/articles',
      optionLabel: (a) => `${a['reference']} — ${a['designation']}`,
    },
    {
      key: 'entrepotId',
      label: 'Entrepôt',
      type: 'select',
      required: true,
      optionsUrl: '/stocks/entrepots',
    },
    { key: 'quantite', label: 'Quantité', type: 'number', required: true, min: 0.001, step: 0.001 },
  ],
};

// ===================== inspections and corrective actions =====================

export const INSPECTIONS: CrudConfig = {
  title: 'Inspections',
  subtitle:
    'Clôture : conclusion, une action corrective par constat majeur ou critique, toutes les actions réalisées.',
  endpoint: '/maintenance/inspections',
  entityLabel: 'inspection',
  writePermission: W_MAINT,
  canEdit: (r) => r['statut'] !== 'CLOTUREE',
  canDelete: (r) => r['statut'] === 'PLANIFIEE',
  columns: [
    { key: 'reference', label: 'Référence', strong: true },
    { key: 'typeInspection', label: 'Type', labels: TYPE_INSPECTION },
    { key: 'zoneInspectee', label: 'Zone' },
    { key: 'dateInspection', label: 'Date', format: 'date' },
    { key: 'inspecteur', label: 'Inspecteur' },
    { key: 'constats', label: 'Constats', format: 'number' },
    { key: 'actionsOuvertes', label: 'Actions ouvertes', format: 'number' },
    {
      key: 'statut',
      label: 'Statut',
      format: 'badge',
      labels: STATUT_INSPECTION,
      badges: STATUT_INSPECTION_BADGE,
    },
  ],
  filters: [
    { key: 'statut', label: 'Statut', options: enumOptions(STATUT_INSPECTION) },
    { key: 'typeInspection', label: 'Type', options: enumOptions(TYPE_INSPECTION) },
  ],
  links: [
    {
      label: 'Constats',
      route: () => '/maintenance/inspections/constats',
      queryParams: (r) => ({ inspectionId: r.id }),
    },
  ],
  actions: [
    {
      label: 'Réalisée',
      icon: 'check',
      path: (r) => `${r.id}/statut`,
      visible: (r) => r['statut'] === 'PLANIFIEE',
      body: () => ({ statut: 'REALISEE' }),
      confirm: 'Marquer l’inspection comme réalisée ?',
      success: 'Inspection réalisée',
    },
    {
      label: 'Clôturer',
      icon: 'check',
      path: (r) => `${r.id}/statut`,
      visible: (r) => r['statut'] === 'REALISEE',
      body: () => ({ statut: 'CLOTUREE' }),
      fields: [
        {
          key: 'commentaire',
          label: 'Conclusion',
          type: 'textarea',
          maxLength: 300,
          hint: 'Vide = conclusion déjà saisie.',
        },
      ],
      success: 'Inspection clôturée',
    },
  ],
  fields: [
    {
      key: 'typeInspection',
      label: 'Type',
      type: 'select',
      required: true,
      options: enumOptions(TYPE_INSPECTION),
    },
    TERMINAL_FIELD,
    { key: 'zoneInspectee', label: 'Zone inspectée', type: 'text', required: true, maxLength: 150 },
    { key: 'dateInspection', label: 'Date', type: 'date', required: true },
    { key: 'inspecteur', label: 'Inspecteur', type: 'text', required: true, maxLength: 150 },
    { key: 'conclusion', label: 'Conclusion', type: 'textarea', maxLength: 1000 },
  ],
};

export const CONSTATS: CrudConfig = {
  title: 'Constats',
  subtitle: 'Saisis sur une inspection réalisée ; un constat critique met son équipement en panne.',
  endpoint: '/maintenance/constats',
  entityLabel: 'constat',
  writePermission: W_MAINT,
  columns: [
    { key: 'inspectionReference', label: 'Inspection', strong: true },
    { key: 'description', label: 'Constat' },
    { key: 'gravite', label: 'Gravité', format: 'badge', labels: GRAVITE, badges: GRAVITE_BADGE },
    { key: 'equipementNom', label: 'Équipement' },
  ],
  filters: [
    {
      key: 'inspectionId',
      label: 'Inspection',
      optionsUrl: '/maintenance/inspections',
      optionLabel: (i) => `${i['reference']} — ${i['zoneInspectee']}`,
    },
  ],
  links: [
    {
      label: 'Actions',
      route: () => '/maintenance/inspections/actions',
      queryParams: (r) => ({ constatId: r.id }),
    },
  ],
  fields: [
    {
      key: 'inspectionId',
      label: 'Inspection',
      type: 'select',
      required: true,
      optionsUrl: '/maintenance/inspections?statut=REALISEE',
      optionLabel: (i) => `${i['reference']} — ${i['zoneInspectee']}`,
    },
    { key: 'description', label: 'Constat', type: 'textarea', required: true, maxLength: 500 },
    { key: 'gravite', label: 'Gravité', type: 'select', required: true, options: enumOptions(GRAVITE) },
    {
      key: 'equipementId',
      label: 'Équipement concerné',
      type: 'select',
      optionsUrl: '/maintenance/equipements',
      optionLabel: equipementLabel,
    },
  ],
};

export const ACTIONS_CORRECTIVES: CrudConfig = {
  title: 'Actions correctives',
  subtitle: 'Chaque action vient d’un constat d’inspection ou d’un incident.',
  endpoint: '/maintenance/actions-correctives',
  entityLabel: 'action corrective',
  writePermission: W_MAINT,
  canEdit: (r) => !['REALISEE', 'VERIFIEE'].includes(String(r['statut'])),
  canDelete: (r) => r['statut'] === 'A_FAIRE',
  columns: [
    { key: 'origine', label: 'Origine', strong: true },
    { key: 'description', label: 'Action' },
    { key: 'responsable', label: 'Responsable' },
    { key: 'echeance', label: 'Échéance', format: 'date' },
    { key: 'enRetard', label: 'En retard', format: 'bool' },
    {
      key: 'statut',
      label: 'Statut',
      format: 'badge',
      labels: STATUT_ACTION,
      badges: STATUT_ACTION_BADGE,
    },
  ],
  filters: [
    { key: 'statut', label: 'Statut', options: enumOptions(STATUT_ACTION) },
    { key: 'enRetard', label: 'Échéance', options: [{ value: 'true', label: 'En retard' }] },
  ],
  actions: [
    {
      label: 'Statut',
      path: (r) => `${r.id}/statut`,
      visible: (r) => r['statut'] !== 'VERIFIEE',
      fields: [
        {
          key: 'statut',
          label: 'Nouveau statut',
          type: 'select',
          required: true,
          options: enumOptions(STATUT_ACTION),
        },
      ],
      success: 'Action mise à jour',
    },
  ],
  fields: [
    {
      key: 'constatId',
      label: 'Constat d’inspection',
      type: 'select',
      optionsUrl: '/maintenance/constats',
      optionLabel: (c) => `${c['inspectionReference']} — ${c['description']}`,
    },
    {
      key: 'incidentId',
      label: 'ou incident',
      type: 'select',
      optionsUrl: '/incidents',
      optionLabel: (i) => `${i['reference']} — ${i['titre']}`,
      hint: 'Choisir un constat OU un incident.',
    },
    { key: 'description', label: 'Action', type: 'textarea', required: true, maxLength: 500 },
    { key: 'responsable', label: 'Responsable', type: 'text', required: true, maxLength: 150 },
    { key: 'echeance', label: 'Échéance', type: 'date', required: true },
  ],
};

// ===================== emergency drills =====================

export const EXERCICES: CrudConfig = {
  title: 'Exercices d’urgence',
  subtitle: 'Bilan après l’exercice (avec au moins un participant), ou annulation motivée.',
  endpoint: '/maintenance/exercices',
  entityLabel: 'exercice',
  writePermission: W_MAINT,
  canEdit: (r) => r['statut'] === 'PLANIFIE',
  canDelete: (r) => r['statut'] !== 'REALISE',
  columns: [
    { key: 'dateHeure', label: 'Date', format: 'datetime', strong: true },
    { key: 'intitule', label: 'Exercice' },
    { key: 'typeExercice', label: 'Type', labels: TYPE_EXERCICE },
    { key: 'lieu', label: 'Lieu' },
    {
      key: 'participation',
      label: 'Présents',
      value: (r) => `${r['presents']} / ${r['participants']}`,
    },
    {
      key: 'statut',
      label: 'Statut',
      format: 'badge',
      labels: STATUT_EXERCICE,
      badges: STATUT_EXERCICE_BADGE,
    },
    { key: 'bilan', label: 'Bilan' },
  ],
  links: [
    {
      label: 'Participants',
      route: () => '/maintenance/exercices/participants',
      queryParams: (r) => ({ exerciceId: r.id }),
    },
  ],
  actions: [
    {
      label: 'Bilan',
      icon: 'check',
      path: (r) => `${r.id}/bilan`,
      visible: (r) => r['statut'] === 'PLANIFIE',
      fields: [
        {
          key: 'statut',
          label: 'Résultat',
          type: 'select',
          required: true,
          options: [
            { value: 'REALISE', label: 'Réalisé' },
            { value: 'ANNULE', label: 'Annulé' },
          ],
        },
        { key: 'bilan', label: 'Bilan ou motif', type: 'textarea', required: true, maxLength: 1000 },
      ],
      success: 'Bilan enregistré',
    },
  ],
  fields: [
    { key: 'intitule', label: 'Intitulé', type: 'text', required: true, maxLength: 150 },
    {
      key: 'typeExercice',
      label: 'Type',
      type: 'select',
      required: true,
      options: enumOptions(TYPE_EXERCICE),
    },
    { key: 'dateHeure', label: 'Date et heure', type: 'datetime', required: true },
    { key: 'lieu', label: 'Lieu', type: 'text', required: true, maxLength: 150 },
    TERMINAL_FIELD,
    { key: 'dureeMinutes', label: 'Durée (min)', type: 'number', min: 1, max: 1440 },
  ],
};

export const PARTICIPANTS: CrudConfig = {
  title: 'Participants',
  subtitle: 'La présence se note après l’exercice.',
  endpoint: '/maintenance/participants',
  entityLabel: 'participant',
  writePermission: W_MAINT,
  columns: [
    { key: 'exerciceIntitule', label: 'Exercice', strong: true },
    { key: 'employeNom', label: 'Participant' },
    { key: 'roleExercice', label: 'Rôle' },
    {
      key: 'present',
      label: 'Présence',
      value: (r) => (r['present'] === null ? '—' : r['present'] ? 'Présent' : 'Absent'),
    },
  ],
  filters: [{ key: 'exerciceId', label: 'Exercice', optionsUrl: '/maintenance/exercices' }],
  fields: [
    {
      key: 'exerciceId',
      label: 'Exercice',
      type: 'select',
      required: true,
      optionsUrl: '/maintenance/exercices',
      optionLabel: (e) => String(e['intitule']),
    },
    {
      key: 'employeId',
      label: 'Participant',
      type: 'select',
      required: true,
      optionsUrl: '/maintenance/personnel',
      optionLabel: personneLabel,
    },
    { key: 'roleExercice', label: 'Rôle', type: 'text', maxLength: 80 },
    {
      key: 'present',
      label: 'Présence',
      type: 'select',
      options: [
        { value: true, label: 'Présent' },
        { value: false, label: 'Absent' },
      ],
      hint: 'Après l’exercice.',
    },
  ],
};

// ===================== incidents =====================

const INCIDENT_COLUMNS: CrudConfig['columns'] = [
  { key: 'reference', label: 'Référence', strong: true },
  { key: 'dateDeclaration', label: 'Déclaré le', format: 'datetime' },
  { key: 'titre', label: 'Incident' },
  { key: 'categorieLibelle', label: 'Catégorie' },
  { key: 'gravite', label: 'Gravité', format: 'badge', labels: GRAVITE, badges: GRAVITE_BADGE },
  { key: 'localisation', label: 'Lieu', value: (r) => r['localisation'] ?? r['equipementNom'] },
  { key: 'enRetard', label: 'Hors délai', format: 'bool' },
  {
    key: 'statut',
    label: 'Statut',
    format: 'badge',
    labels: STATUT_INCIDENT,
    badges: STATUT_INCIDENT_BADGE,
  },
];

const INCIDENT_FIELDS: CrudConfig['fields'] = [
  { key: 'titre', label: 'Titre', type: 'text', required: true, maxLength: 150 },
  {
    key: 'categorieId',
    label: 'Catégorie',
    type: 'select',
    required: true,
    optionsUrl: '/incidents/categories',
  },
  {
    key: 'gravite',
    label: 'Gravité',
    type: 'select',
    options: enumOptions(GRAVITE),
    hint: 'Vide = gravité habituelle de la catégorie.',
  },
  { key: 'description', label: 'Description', type: 'textarea', required: true, maxLength: 4000 },
  { key: 'localisation', label: 'Lieu', type: 'text', maxLength: 150 },
  TERMINAL_FIELD,
  {
    key: 'equipementId',
    label: 'Équipement concerné',
    type: 'select',
    optionsUrl: '/maintenance/equipements',
    optionLabel: equipementLabel,
  },
];

export const INCIDENTS: CrudConfig = {
  title: 'Incidents',
  subtitle:
    'Déclaré → en cours → résolu → clos ; un incident majeur met son équipement en panne, un critique alerte les techniciens.',
  endpoint: '/incidents',
  entityLabel: 'incident',
  writePermission: W_INC,
  dashboardEndpoint: '/incidents/tableau-de-bord',
  searchPlaceholder: 'Référence, titre, lieu…',
  canEdit: (r) => ['DECLARE', 'EN_COURS'].includes(String(r['statut'])),
  canDelete: false,
  columns: INCIDENT_COLUMNS,
  filters: [
    { key: 'statut', label: 'Statut', options: enumOptions(STATUT_INCIDENT) },
    { key: 'gravite', label: 'Gravité', options: enumOptions(GRAVITE) },
    { key: 'enRetard', label: 'Délai', options: [{ value: 'true', label: 'Hors délai' }] },
  ],
  links: [
    {
      label: 'Historique',
      route: () => '/incidents/historique',
      queryParams: (r) => ({ incidentId: r.id }),
    },
  ],
  actions: [
    {
      label: 'Statut',
      path: (r) => `${r.id}/statut`,
      visible: (r) => !['CLOS', 'ANNULE'].includes(String(r['statut'])),
      fields: [
        {
          key: 'statut',
          label: 'Nouveau statut',
          type: 'select',
          required: true,
          options: enumOptions(STATUT_INCIDENT),
        },
        {
          key: 'commentaire',
          label: 'Commentaire',
          type: 'text',
          maxLength: 300,
          hint: 'Obligatoire pour résoudre, rouvrir ou annuler.',
        },
      ],
      success: 'Incident mis à jour',
    },
    {
      label: 'Commenter',
      path: (r) => `${r.id}/commentaires`,
      visible: (r) => !['CLOS', 'ANNULE'].includes(String(r['statut'])),
      fields: [
        { key: 'commentaire', label: 'Commentaire', type: 'text', required: true, maxLength: 500 },
      ],
      success: 'Commentaire ajouté',
    },
  ],
  fields: INCIDENT_FIELDS,
};

export const HISTORIQUE_INCIDENTS: CrudConfig = {
  title: 'Historique des incidents',
  endpoint: '/incidents/actions',
  entityLabel: 'étape',
  canCreate: false,
  canEdit: false,
  canDelete: false,
  columns: [
    { key: 'dateAction', label: 'Date', format: 'datetime', strong: true },
    { key: 'incidentReference', label: 'Incident' },
    { key: 'typeAction', label: 'Étape', labels: TYPE_ACTION_INCIDENT },
    { key: 'description', label: 'Détail' },
    { key: 'auteur', label: 'Par' },
  ],
  filters: [
    {
      key: 'incidentId',
      label: 'Incident',
      optionsUrl: '/incidents',
      optionLabel: (i) => `${i['reference']} — ${i['titre']}`,
    },
  ],
  fields: [],
};

export const CATEGORIES_INCIDENTS: CrudConfig = {
  title: 'Catégories d’incidents',
  endpoint: '/incidents/categories',
  entityLabel: 'catégorie',
  writePermission: W_INC,
  columns: [
    { key: 'code', label: 'Code', strong: true },
    { key: 'libelle', label: 'Catégorie' },
    {
      key: 'graviteDefaut',
      label: 'Gravité habituelle',
      format: 'badge',
      labels: GRAVITE,
      badges: GRAVITE_BADGE,
    },
    { key: 'delaiResolutionHeures', label: 'Délai de résolution (h)', format: 'number' },
  ],
  fields: [
    { key: 'code', label: 'Code', type: 'text', required: true, maxLength: 20 },
    { key: 'libelle', label: 'Libellé', type: 'text', required: true, maxLength: 100 },
    {
      key: 'graviteDefaut',
      label: 'Gravité habituelle',
      type: 'select',
      required: true,
      options: enumOptions(GRAVITE),
    },
    {
      key: 'delaiResolutionHeures',
      label: 'Délai de résolution (h)',
      type: 'number',
      required: true,
      min: 1,
    },
  ],
};

/** Any staff member with INCIDENTS_DECLARER: declare an incident and follow one's declarations. */
export const MES_INCIDENTS: CrudConfig = {
  title: 'Signaler un incident',
  subtitle: 'Vos déclarations et leur avancement ; les équipes techniques sont prévenues.',
  endpoint: '/incidents/mes-declarations',
  entityLabel: 'incident',
  writePermission: 'INCIDENTS_DECLARER',
  canEdit: false,
  canDelete: false,
  columns: INCIDENT_COLUMNS,
  fields: INCIDENT_FIELDS,
  emptyMessage: 'Vous n’avez déclaré aucun incident.',
};
