import { CrudConfig, enumOptions } from '../../shared/crud/crud.model';

/**
 * Screens of the "Fret et communication" module:
 *  - freight (/api/fret, FRET_GERER to write);
 *  - announcements and notifications (/api/communication, COMMUNICATION_GERER);
 *  - "Mes notifications" (any logged-in user) and the public announcements.
 */

const W_FRET = 'FRET_GERER' as const;
const W_COM = 'COMMUNICATION_GERER' as const;

const NATURE = {
  GENERAL: 'Général',
  PERISSABLE: 'Périssable',
  DANGEREUX: 'Dangereux',
  VALEUR: 'Valeur',
  ANIMAUX_VIVANTS: 'Animaux vivants',
  POSTE: 'Poste',
};
const STATUT_FRET = {
  RECUE: 'Reçue',
  CONTROLEE: 'Contrôlée',
  CHARGEE: 'Chargée',
  EN_TRANSIT: 'En transit',
  ARRIVEE: 'Arrivée',
  LIVREE: 'Livrée',
  BLOQUEE: 'Bloquée',
};
const STATUT_FRET_BADGE = {
  RECUE: 'badge-neutral',
  CONTROLEE: 'badge-info',
  CHARGEE: 'badge-info',
  EN_TRANSIT: 'badge-warning',
  ARRIVEE: 'badge-success',
  LIVREE: 'badge-success',
  BLOQUEE: 'badge-danger',
};
const TYPE_TACHE = {
  CONTROLE_SURETE: 'Contrôle de sûreté',
  PESEE: 'Pesée',
  DOUANE: 'Douane',
  CHARGEMENT: 'Chargement',
  DECHARGEMENT: 'Déchargement',
  LIVRAISON: 'Livraison',
};
const STATUT_TACHE = { A_FAIRE: 'À faire', EN_COURS: 'En cours', FAITE: 'Faite' };
const STATUT_TACHE_BADGE = {
  A_FAIRE: 'badge-warning',
  EN_COURS: 'badge-info',
  FAITE: 'badge-success',
};
const TYPE_ANNONCE = {
  INFORMATION: 'Information',
  RETARD: 'Retard',
  EMBARQUEMENT: 'Embarquement',
  SECURITE: 'Sécurité',
  URGENCE: 'Urgence',
};
const PRIORITE = { NORMALE: 'Normale', HAUTE: 'Haute', CRITIQUE: 'Critique' };
const PRIORITE_BADGE = {
  NORMALE: 'badge-neutral',
  HAUTE: 'badge-warning',
  CRITIQUE: 'badge-danger',
};
const CATEGORIE_NOTIFICATION = {
  VOL: 'Vols',
  FRET: 'Fret',
  STOCK: 'Stocks',
  MAINTENANCE: 'Maintenance',
  RH: 'RH',
  FACTURATION: 'Facturation',
  SYSTEME: 'Système',
};
const ROLES = [
  { value: 'ADMIN', label: 'Administrateurs' },
  { value: 'AGENT_OPERATIONS', label: 'Agents des opérations' },
  { value: 'AGENT_FRET', label: 'Agents du fret' },
  { value: 'AGENT_STOCK', label: 'Agents de stock' },
  { value: 'AGENT_PARKING', label: 'Agents de parking' },
  { value: 'RESPONSABLE_FACTURATION', label: 'Facturation' },
  { value: 'RESPONSABLE_RH', label: 'Ressources humaines' },
  { value: 'TECHNICIEN', label: 'Techniciens' },
];

// ===================== freight =====================

export const EXPEDITIONS: CrudConfig = {
  title: 'Expéditions de fret',
  subtitle:
    'Contrôlée seulement après le contrôle de sûreté ; chargée seulement sur un vol pas encore parti.',
  endpoint: '/fret/expeditions',
  entityLabel: 'expédition',
  writePermission: W_FRET,
  dashboardEndpoint: '/fret/tableau-de-bord',
  searchPlaceholder: 'LTA, expéditeur, destination…',
  canEdit: (r) => ['RECUE', 'CONTROLEE', 'BLOQUEE'].includes(String(r['statut'])),
  canDelete: (r) => r['statut'] === 'RECUE',
  columns: [
    { key: 'numeroLta', label: 'LTA', strong: true },
    { key: 'compagnieNom', label: 'Compagnie' },
    { key: 'volNumero', label: 'Vol' },
    { key: 'trajet', label: 'Trajet', value: (r) => `${r['origine']} → ${r['destination']}` },
    { key: 'nature', label: 'Nature', labels: NATURE },
    { key: 'nombreColis', label: 'Colis', format: 'number' },
    { key: 'poidsKg', label: 'Poids (kg)', format: 'number' },
    {
      key: 'statut',
      label: 'Statut',
      format: 'badge',
      labels: STATUT_FRET,
      badges: STATUT_FRET_BADGE,
    },
  ],
  fields: [
    {
      key: 'numeroLta',
      label: 'Numéro de LTA',
      type: 'text',
      required: true,
      pattern: /^[0-9]{3}-[0-9]{8}$/,
      patternMessage: 'Format : 199-12345678.',
    },
    {
      key: 'compagnieId',
      label: 'Compagnie',
      type: 'select',
      required: true,
      optionsUrl: '/operations/compagnies',
    },
    {
      key: 'volId',
      label: 'Vol',
      type: 'select',
      optionsUrl: '/vols',
      optionLabel: (v) =>
        `${v['numeroVol']} — ${String(v['dateHeureDepart']).slice(0, 16).replace('T', ' ')}`,
    },
    { key: 'expediteur', label: 'Expéditeur', type: 'text', required: true, maxLength: 150 },
    { key: 'destinataire', label: 'Destinataire', type: 'text', required: true, maxLength: 150 },
    { key: 'origine', label: 'Origine', type: 'text', required: true, maxLength: 60 },
    { key: 'destination', label: 'Destination', type: 'text', required: true, maxLength: 60 },
    {
      key: 'nature',
      label: 'Nature',
      type: 'select',
      required: true,
      options: enumOptions(NATURE),
    },
    { key: 'nombreColis', label: 'Nombre de colis', type: 'number', required: true, min: 1 },
    { key: 'poidsKg', label: 'Poids (kg)', type: 'number', required: true, min: 0.01, step: 0.01 },
    { key: 'volumeM3', label: 'Volume (m³)', type: 'number', min: 0.001, step: 0.001 },
    {
      key: 'declarationDangereuse',
      label: 'Déclaration de marchandises dangereuses (DGD)',
      type: 'checkbox',
    },
    { key: 'commentaire', label: 'Commentaire', type: 'text', maxLength: 300 },
  ],
  filters: [
    { key: 'statut', label: 'Statut', options: enumOptions(STATUT_FRET) },
    { key: 'nature', label: 'Nature', options: enumOptions(NATURE) },
  ],
  actions: [
    {
      label: 'Statut',
      path: (r) => `${r.id}/statut`,
      visible: (r) => r['statut'] !== 'LIVREE',
      fields: [
        {
          key: 'statut',
          label: 'Nouveau statut',
          type: 'select',
          required: true,
          options: enumOptions(STATUT_FRET),
        },
        { key: 'lieu', label: 'Lieu', type: 'text', maxLength: 100 },
        {
          key: 'commentaire',
          label: 'Commentaire',
          type: 'text',
          maxLength: 300,
          hint: 'Obligatoire pour bloquer une expédition.',
        },
      ],
      success: 'Statut mis à jour',
    },
  ],
  links: [
    { label: 'Suivi', route: () => '/fret/suivi', queryParams: (r) => ({ expeditionId: r.id }) },
    { label: 'Tâches', route: () => '/fret/taches', queryParams: (r) => ({ expeditionId: r.id }) },
  ],
};

export const TACHES_FRET: CrudConfig = {
  title: 'Tâches de fret',
  endpoint: '/fret/taches',
  entityLabel: 'tâche',
  writePermission: W_FRET,
  canEdit: (r) => r['statut'] !== 'FAITE',
  columns: [
    { key: 'numeroLta', label: 'LTA', strong: true },
    { key: 'typeTache', label: 'Tâche', labels: TYPE_TACHE },
    { key: 'assigneA', label: 'Assignée à' },
    { key: 'echeance', label: 'Échéance', format: 'datetime' },
    {
      key: 'statut',
      label: 'Statut',
      format: 'badge',
      labels: STATUT_TACHE,
      badges: STATUT_TACHE_BADGE,
    },
    { key: 'commentaire', label: 'Commentaire' },
  ],
  fields: [
    {
      key: 'expeditionId',
      label: 'Expédition',
      type: 'select',
      required: true,
      optionsUrl: '/fret/expeditions',
      optionLabel: (e) => String(e['numeroLta']),
    },
    {
      key: 'typeTache',
      label: 'Tâche',
      type: 'select',
      required: true,
      options: enumOptions(TYPE_TACHE),
    },
    { key: 'assigneA', label: 'Assignée à', type: 'text', maxLength: 150 },
    { key: 'echeance', label: 'Échéance', type: 'datetime' },
    { key: 'commentaire', label: 'Commentaire', type: 'text', maxLength: 300 },
  ],
  filters: [
    {
      key: 'expeditionId',
      label: 'Expédition',
      optionsUrl: '/fret/expeditions',
      optionLabel: (e) => String(e['numeroLta']),
    },
    { key: 'statut', label: 'Statut', options: enumOptions(STATUT_TACHE) },
  ],
  actions: [
    {
      label: 'Statut',
      path: (r) => `${r.id}/statut`,
      visible: (r) => r['statut'] !== 'FAITE',
      fields: [
        {
          key: 'statut',
          label: 'Nouveau statut',
          type: 'select',
          required: true,
          options: enumOptions(STATUT_TACHE),
        },
        { key: 'commentaire', label: 'Commentaire', type: 'text', maxLength: 300 },
      ],
      success: 'Tâche mise à jour',
    },
  ],
};

export const SUIVI_FRET: CrudConfig = {
  title: 'Suivi des expéditions',
  endpoint: '/fret/historique',
  entityLabel: 'étape',
  canCreate: false,
  canEdit: false,
  canDelete: false,
  columns: [
    { key: 'numeroLta', label: 'LTA', strong: true },
    { key: 'dateHeure', label: 'Date', format: 'datetime' },
    { key: 'ancienStatut', label: 'Avant', labels: STATUT_FRET },
    {
      key: 'nouveauStatut',
      label: 'Après',
      format: 'badge',
      labels: STATUT_FRET,
      badges: STATUT_FRET_BADGE,
    },
    { key: 'lieu', label: 'Lieu' },
    { key: 'commentaire', label: 'Commentaire' },
    { key: 'auteur', label: 'Par' },
  ],
  fields: [],
  filters: [
    {
      key: 'expeditionId',
      label: 'Expédition',
      optionsUrl: '/fret/expeditions',
      optionLabel: (e) => String(e['numeroLta']),
    },
  ],
};

// ===================== communication =====================

export const ANNONCES: CrudConfig = {
  title: 'Annonces aéroport',
  subtitle: 'Diffusées au public (écrans, site) entre le début et la fin de diffusion.',
  endpoint: '/communication/annonces',
  entityLabel: 'annonce',
  writePermission: W_COM,
  columns: [
    { key: 'titre', label: 'Titre', strong: true },
    { key: 'typeAnnonce', label: 'Type', labels: TYPE_ANNONCE },
    {
      key: 'priorite',
      label: 'Priorité',
      format: 'badge',
      labels: PRIORITE,
      badges: PRIORITE_BADGE,
    },
    { key: 'volNumero', label: 'Vol' },
    { key: 'debutDiffusion', label: 'Début', format: 'datetime' },
    { key: 'finDiffusion', label: 'Fin', format: 'datetime' },
    {
      key: 'enDiffusion',
      label: 'Diffusée',
      format: 'badge',
      labels: { true: 'En ce moment', false: 'Non' },
      badges: { true: 'badge-success', false: 'badge-neutral' },
    },
  ],
  fields: [
    { key: 'titre', label: 'Titre', type: 'text', required: true, maxLength: 120 },
    { key: 'message', label: 'Message', type: 'textarea', required: true, maxLength: 1000 },
    {
      key: 'typeAnnonce',
      label: 'Type',
      type: 'select',
      required: true,
      options: enumOptions(TYPE_ANNONCE),
    },
    {
      key: 'priorite',
      label: 'Priorité',
      type: 'select',
      options: enumOptions(PRIORITE),
      default: 'NORMALE',
    },
    {
      key: 'volId',
      label: 'Vol concerné',
      type: 'select',
      optionsUrl: '/vols',
      optionLabel: (v) => String(v['numeroVol']),
    },
    { key: 'debutDiffusion', label: 'Début de diffusion', type: 'datetime', required: true },
    { key: 'finDiffusion', label: 'Fin de diffusion', type: 'datetime', required: true },
    { key: 'active', label: 'Active', type: 'checkbox', default: true },
  ],
};

export const NOTIFICATIONS: CrudConfig = {
  title: 'Notifications envoyées',
  subtitle:
    'Une notification est envoyée à tous les utilisateurs actifs du rôle choisi (ou à tous).',
  endpoint: '/communication/notifications',
  entityLabel: 'notification',
  writePermission: W_COM,
  canEdit: false,
  columns: [
    { key: 'titre', label: 'Titre', strong: true },
    { key: 'categorie', label: 'Catégorie', labels: CATEGORIE_NOTIFICATION },
    {
      key: 'priorite',
      label: 'Priorité',
      format: 'badge',
      labels: PRIORITE,
      badges: PRIORITE_BADGE,
    },
    { key: 'roleCible', label: 'Destinataires', value: (r) => r['roleCible'] ?? 'Tous' },
    { key: 'dateCreation', label: 'Envoyée le', format: 'datetime' },
    { key: 'lus', label: 'Lue par', value: (r) => `${r['lues']} / ${r['destinataires']}` },
  ],
  fields: [
    { key: 'titre', label: 'Titre', type: 'text', required: true, maxLength: 120 },
    { key: 'message', label: 'Message', type: 'textarea', required: true, maxLength: 1000 },
    {
      key: 'categorie',
      label: 'Catégorie',
      type: 'select',
      required: true,
      options: enumOptions(CATEGORIE_NOTIFICATION),
    },
    {
      key: 'priorite',
      label: 'Priorité',
      type: 'select',
      options: enumOptions(PRIORITE),
      default: 'NORMALE',
    },
    {
      key: 'roleCible',
      label: 'Destinataires',
      type: 'select',
      options: ROLES,
      hint: 'Vide : tous les utilisateurs actifs.',
    },
  ],
  filters: [{ key: 'categorie', label: 'Catégorie', options: enumOptions(CATEGORIE_NOTIFICATION) }],
};

export const MES_NOTIFICATIONS: CrudConfig = {
  title: 'Mes notifications',
  endpoint: '/communication/mes-notifications',
  entityLabel: 'notification',
  canCreate: false,
  canEdit: false,
  canDelete: false,
  columns: [
    { key: 'titre', label: 'Titre', strong: true },
    { key: 'message', label: 'Message' },
    { key: 'categorie', label: 'Catégorie', labels: CATEGORIE_NOTIFICATION },
    {
      key: 'priorite',
      label: 'Priorité',
      format: 'badge',
      labels: PRIORITE,
      badges: PRIORITE_BADGE,
    },
    { key: 'dateCreation', label: 'Reçue le', format: 'datetime' },
    {
      key: 'lue',
      label: 'État',
      format: 'badge',
      labels: { true: 'Lue', false: 'Non lue' },
      badges: { true: 'badge-neutral', false: 'badge-info' },
    },
  ],
  fields: [],
  actions: [
    {
      label: 'Marquer comme lue',
      path: (r) => `${r.id}/lecture`,
      visible: (r) => !r['lue'],
      success: 'Notification lue',
    },
  ],
  emptyMessage: 'Vous n’avez aucune notification.',
};

export const ANNONCES_PUBLIQUES: CrudConfig = {
  title: 'Annonces',
  subtitle: 'Informations en cours à l’aéroport.',
  endpoint: '/communication/annonces/actives',
  entityLabel: 'annonce',
  canCreate: false,
  canEdit: false,
  canDelete: false,
  columns: [
    {
      key: 'priorite',
      label: 'Priorité',
      format: 'badge',
      labels: PRIORITE,
      badges: PRIORITE_BADGE,
    },
    { key: 'titre', label: 'Annonce', strong: true },
    { key: 'message', label: 'Message' },
    { key: 'volNumero', label: 'Vol' },
    { key: 'finDiffusion', label: "Jusqu'au", format: 'datetime' },
  ],
  fields: [],
  emptyMessage: 'Aucune annonce en ce moment.',
};
