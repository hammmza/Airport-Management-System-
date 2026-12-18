import { CrudAction, CrudConfig, CrudField, Row, enumOptions } from '../../shared/crud/crud.model';
import {
  FONCTION_EQUIPAGE,
  RESULTAT_CONTROLE,
  RESULTAT_CONTROLE_BADGE,
  STATUT_AVION,
  STATUT_AVION_BADGE,
  STATUT_ESCALE,
  STATUT_ESCALE_BADGE,
  STATUT_RESSOURCE,
  STATUT_RESSOURCE_BADGE,
  STATUT_TACHE,
  STATUT_TACHE_BADGE,
  STATUT_VOL,
  STATUT_VOL_BADGE,
  TYPE_ACCES,
  TYPE_CONTROLE,
  TYPE_ENGIN,
  TYPE_MOUVEMENT_PISTE,
  TYPE_MOUVEMENT_VOL,
  TYPE_TACHE,
  aujourdhui,
} from './operations.labels';

/**
 * Screens of the "Vols et opérations" module, described as CrudConfig objects.
 * Endpoints: backend package com.airport.operations (prefix /api/operations).
 * Writing needs the VOLS_GERER permission (SecurityConfig.MODULE_RULES).
 */

const W = 'VOLS_GERER' as const;

// ---------- reusable select fields ----------

/** "TU712 — 28/11 08:30" in the flight selects. */
function volLabel(vol: Row): string {
  const depart = String(vol['dateHeureDepart'] ?? '');
  const date = depart ? `${depart.slice(8, 10)}/${depart.slice(5, 7)} ${depart.slice(11, 16)}` : '';
  return `${vol['numeroVol']} — ${date}`;
}

const VOL_FIELD: CrudField = {
  key: 'volId',
  label: 'Vol',
  type: 'select',
  required: true,
  optionsUrl: '/operations/vols',
  optionLabel: volLabel,
};
const AVION_FIELD: CrudField = {
  key: 'avionId',
  label: 'Avion',
  type: 'select',
  required: true,
  optionsUrl: '/operations/avions',
  optionLabel: (a) => `${a['immatriculation']} (${a['modeleCode']})`,
};
const COMPAGNIE_FIELD: CrudField = {
  key: 'compagnieId',
  label: 'Compagnie',
  type: 'select',
  required: true,
  optionsUrl: '/operations/compagnies',
};
const TERMINAL_FIELD: CrudField = {
  key: 'terminalId',
  label: 'Terminal',
  type: 'select',
  required: true,
  optionsUrl: '/operations/terminaux',
};
const STATUT_RESSOURCE_FIELD: CrudField = {
  key: 'statut',
  label: 'État',
  type: 'select',
  options: enumOptions(STATUT_RESSOURCE),
  default: 'DISPONIBLE',
};
const CODE_FIELD: CrudField = {
  key: 'code',
  label: 'Code',
  type: 'text',
  required: true,
  maxLength: 10,
};
const ACTIF_FIELD: CrudField = { key: 'actif', label: 'Actif', type: 'checkbox', default: true };
const DEBUT_FIELD: CrudField = { key: 'debut', label: 'Début', type: 'datetime', required: true };
const FIN_FIELD: CrudField = { key: 'fin', label: 'Fin', type: 'datetime', required: true };

const ETAT_COLUMN = {
  key: 'statut',
  label: 'État',
  format: 'badge' as const,
  labels: STATUT_RESSOURCE,
  badges: STATUT_RESSOURCE_BADGE,
};

/** "Change status" action: a select of the next status + an optional comment. */
function changementStatut(labels: Record<string, string>, finals: string[]): CrudAction {
  return {
    label: 'Statut',
    path: (row) => `${row.id}/statut`,
    visible: (row) => !finals.includes(String(row['statut'])),
    fields: [
      {
        key: 'statut',
        label: 'Nouveau statut',
        type: 'select',
        required: true,
        options: enumOptions(labels),
      },
      { key: 'commentaire', label: 'Commentaire', type: 'text', maxLength: 300 },
    ],
    success: 'Statut mis à jour',
  };
}

// ---------- flights ----------

const VOL_COLUMNS = [
  { key: 'numeroVol', label: 'Vol', strong: true },
  { key: 'compagnieNom', label: 'Compagnie' },
  {
    key: 'trajet',
    label: 'Trajet',
    value: (r: Row) => `${r['aeroportDepart']} → ${r['aeroportArrivee']}`,
  },
  { key: 'dateHeureDepart', label: 'Départ', format: 'datetime' as const },
  { key: 'dateHeureArrivee', label: 'Arrivée', format: 'datetime' as const },
  { key: 'avionImmatriculation', label: 'Avion' },
  { key: 'porteCode', label: 'Porte' },
  { key: 'reservations', label: 'Réserv.', format: 'number' as const },
  {
    key: 'statut',
    label: 'Statut',
    format: 'badge' as const,
    labels: STATUT_VOL,
    badges: STATUT_VOL_BADGE,
  },
];

const VOL_FIELDS: CrudField[] = [
  {
    key: 'numeroVol',
    label: 'Numéro de vol',
    type: 'text',
    required: true,
    pattern: /^[A-Za-z0-9]{2}[0-9]{1,4}[A-Za-z]?$/,
    patternMessage: 'Format attendu : TU712.',
  },
  COMPAGNIE_FIELD,
  {
    ...AVION_FIELD,
    required: false,
    hint: "Facultatif. L'avion doit être en service et appartenir à la compagnie.",
  },
  {
    key: 'aeroportDepart',
    label: 'Aéroport de départ',
    type: 'text',
    required: true,
    maxLength: 60,
  },
  {
    key: 'aeroportArrivee',
    label: "Aéroport d'arrivée",
    type: 'text',
    required: true,
    maxLength: 60,
  },
  { key: 'dateHeureDepart', label: 'Départ', type: 'datetime', required: true },
  { key: 'dateHeureArrivee', label: 'Arrivée', type: 'datetime', required: true },
  { key: 'capacite', label: 'Capacité (sièges)', type: 'number', required: true, min: 1 },
];

const VOL_ACTIONS: CrudAction[] = [changementStatut(STATUT_VOL, ['ARRIVE', 'ANNULE'])];

export const VOLS_DU_JOUR: CrudConfig = {
  title: 'Vols du jour',
  subtitle: 'Départs et arrivées, statuts et portes',
  endpoint: '/operations/vols',
  entityLabel: 'vol',
  writePermission: W,
  dashboardEndpoint: '/operations/tableau-de-bord',
  initialFilters: () => ({ date: aujourdhui() }),
  canCreate: false,
  canDelete: false,
  searchPlaceholder: 'Vol, compagnie, destination…',
  columns: VOL_COLUMNS,
  fields: VOL_FIELDS,
  filters: [
    { key: 'date', label: 'Jour', type: 'date' },
    { key: 'statut', label: 'Statut', options: enumOptions(STATUT_VOL) },
  ],
  actions: VOL_ACTIONS,
  links: [
    {
      label: 'Historique',
      route: () => '/operations/vols/historique',
      queryParams: (r) => ({ volId: r.id }),
    },
  ],
  emptyMessage: 'Aucun vol ce jour-là.',
};

export const VOLS: CrudConfig = {
  title: 'Vols et horaires',
  subtitle:
    'Un avion doit rester 45 min au sol entre deux vols ; un vol avec des réservations ne se supprime pas.',
  endpoint: '/operations/vols',
  entityLabel: 'vol',
  writePermission: W,
  searchPlaceholder: 'Vol, compagnie, destination…',
  columns: VOL_COLUMNS,
  fields: VOL_FIELDS,
  filters: [
    { key: 'date', label: 'Jour', type: 'date' },
    { key: 'statut', label: 'Statut', options: enumOptions(STATUT_VOL) },
    { key: 'compagnieId', label: 'Compagnie', optionsUrl: '/operations/compagnies' },
  ],
  actions: VOL_ACTIONS,
  links: [
    {
      label: 'Historique',
      route: () => '/operations/vols/historique',
      queryParams: (r) => ({ volId: r.id }),
    },
  ],
};

export const MOUVEMENTS: CrudConfig = {
  title: 'Historique des vols',
  subtitle: 'Créations, changements de statut, d’horaires et d’avion',
  endpoint: '/operations/mouvements',
  entityLabel: 'mouvement',
  canCreate: false,
  canEdit: false,
  canDelete: false,
  columns: [
    { key: 'volNumero', label: 'Vol', strong: true },
    { key: 'dateHeure', label: 'Date', format: 'datetime' },
    { key: 'typeMouvement', label: 'Type', labels: TYPE_MOUVEMENT_VOL },
    { key: 'ancienStatut', label: 'Avant', labels: STATUT_VOL },
    { key: 'nouveauStatut', label: 'Après', labels: STATUT_VOL },
    { key: 'commentaire', label: 'Commentaire' },
    { key: 'auteur', label: 'Par' },
  ],
  fields: [],
  filters: [{ key: 'volId', label: 'Vol', optionsUrl: '/operations/vols', optionLabel: volLabel }],
};

// ---------- fleet ----------

export const COMPAGNIES: CrudConfig = {
  title: 'Compagnies aériennes',
  endpoint: '/operations/compagnies',
  entityLabel: 'compagnie',
  writePermission: W,
  searchPlaceholder: 'Nom ou code',
  columns: [
    { key: 'codeIata', label: 'IATA', strong: true },
    { key: 'codeOaci', label: 'OACI' },
    { key: 'nom', label: 'Nom' },
    { key: 'pays', label: 'Pays' },
    { key: 'actif', label: 'Active', format: 'bool' },
  ],
  fields: [
    {
      key: 'codeIata',
      label: 'Code IATA',
      type: 'text',
      required: true,
      pattern: /^[A-Za-z0-9]{2,3}$/,
      patternMessage: '2 ou 3 lettres ou chiffres.',
    },
    {
      key: 'codeOaci',
      label: 'Code OACI',
      type: 'text',
      pattern: /^[A-Za-z]{3,4}$/,
      patternMessage: '3 ou 4 lettres.',
    },
    { key: 'nom', label: 'Nom', type: 'text', required: true, maxLength: 100 },
    { key: 'pays', label: 'Pays', type: 'text', maxLength: 60 },
    ACTIF_FIELD,
  ],
};

export const MODELES: CrudConfig = {
  title: "Modèles d'avion",
  endpoint: '/operations/modeles',
  entityLabel: 'modèle',
  writePermission: W,
  columns: [
    { key: 'code', label: 'Code', strong: true },
    { key: 'constructeur', label: 'Constructeur' },
    { key: 'designation', label: 'Désignation' },
    { key: 'capaciteEconomique', label: 'Éco.', format: 'number' },
    { key: 'capaciteAffaires', label: 'Affaires', format: 'number' },
    { key: 'capaciteTotale', label: 'Total', format: 'number' },
    { key: 'autonomieKm', label: 'Autonomie (km)', format: 'number' },
  ],
  fields: [
    CODE_FIELD,
    { key: 'constructeur', label: 'Constructeur', type: 'text', required: true, maxLength: 60 },
    { key: 'designation', label: 'Désignation', type: 'text', required: true, maxLength: 60 },
    {
      key: 'capaciteEconomique',
      label: 'Sièges économique',
      type: 'number',
      required: true,
      min: 0,
    },
    {
      key: 'capaciteAffaires',
      label: 'Sièges affaires',
      type: 'number',
      required: true,
      min: 0,
      default: 0,
    },
    { key: 'autonomieKm', label: 'Autonomie (km)', type: 'number', min: 1 },
  ],
};

export const AVIONS: CrudConfig = {
  title: 'Avions',
  endpoint: '/operations/avions',
  entityLabel: 'avion',
  writePermission: W,
  searchPlaceholder: 'Immatriculation, compagnie…',
  columns: [
    { key: 'immatriculation', label: 'Immatriculation', strong: true },
    { key: 'modeleCode', label: 'Modèle' },
    { key: 'capacite', label: 'Sièges', format: 'number' },
    { key: 'compagnieNom', label: 'Compagnie' },
    { key: 'dateMiseService', label: 'Mise en service', format: 'date' },
    {
      key: 'statut',
      label: 'Statut',
      format: 'badge',
      labels: STATUT_AVION,
      badges: STATUT_AVION_BADGE,
    },
  ],
  fields: [
    {
      key: 'immatriculation',
      label: 'Immatriculation',
      type: 'text',
      required: true,
      pattern: /^[A-Za-z0-9]{1,2}-?[A-Za-z0-9]{2,6}$/,
      patternMessage: 'Exemple : TS-IMW.',
    },
    {
      key: 'modeleId',
      label: 'Modèle',
      type: 'select',
      required: true,
      optionsUrl: '/operations/modeles',
    },
    COMPAGNIE_FIELD,
    { key: 'dateMiseService', label: 'Mise en service', type: 'date' },
    {
      key: 'statut',
      label: 'Statut',
      type: 'select',
      options: enumOptions(STATUT_AVION),
      default: 'EN_SERVICE',
    },
  ],
  filters: [
    { key: 'compagnieId', label: 'Compagnie', optionsUrl: '/operations/compagnies' },
    { key: 'statut', label: 'Statut', options: enumOptions(STATUT_AVION) },
  ],
};

// ---------- runways and slots ----------

export const PISTES: CrudConfig = {
  title: 'Pistes',
  endpoint: '/operations/pistes',
  entityLabel: 'piste',
  writePermission: W,
  columns: [
    { key: 'code', label: 'Piste', strong: true },
    { key: 'longueurM', label: 'Longueur (m)', format: 'number' },
    { key: 'largeurM', label: 'Largeur (m)', format: 'number' },
    { key: 'revetement', label: 'Revêtement' },
    ETAT_COLUMN,
  ],
  fields: [
    { ...CODE_FIELD, hint: 'Exemple : 01/19.' },
    { key: 'longueurM', label: 'Longueur (m)', type: 'number', required: true, min: 1 },
    { key: 'largeurM', label: 'Largeur (m)', type: 'number', required: true, min: 1 },
    { key: 'revetement', label: 'Revêtement', type: 'text', maxLength: 30 },
    STATUT_RESSOURCE_FIELD,
  ],
};

export const CRENEAUX: CrudConfig = {
  title: 'Créneaux de piste',
  subtitle: 'Deux créneaux ne peuvent pas se chevaucher sur la même piste.',
  endpoint: '/operations/creneaux',
  entityLabel: 'créneau',
  writePermission: W,
  initialFilters: () => ({ date: aujourdhui() }),
  columns: [
    { key: 'pisteCode', label: 'Piste', strong: true },
    { key: 'volNumero', label: 'Vol' },
    { key: 'typeMouvement', label: 'Mouvement', labels: TYPE_MOUVEMENT_PISTE },
    { key: 'debut', label: 'Début', format: 'datetime' },
    { key: 'fin', label: 'Fin', format: 'datetime' },
  ],
  fields: [
    VOL_FIELD,
    {
      key: 'pisteId',
      label: 'Piste',
      type: 'select',
      required: true,
      optionsUrl: '/operations/pistes',
    },
    {
      key: 'typeMouvement',
      label: 'Mouvement',
      type: 'select',
      required: true,
      options: enumOptions(TYPE_MOUVEMENT_PISTE),
    },
    {
      key: 'debut',
      label: 'Début',
      type: 'datetime',
      hint: 'Vide : 5 min à partir du départ (ou avant l’arrivée).',
    },
    { key: 'fin', label: 'Fin', type: 'datetime' },
  ],
  filters: [
    { key: 'date', label: 'Jour', type: 'date' },
    { key: 'pisteId', label: 'Piste', optionsUrl: '/operations/pistes' },
  ],
};

// ---------- gates and stands ----------

export const PORTES: CrudConfig = {
  title: "Portes d'embarquement",
  endpoint: '/operations/portes',
  entityLabel: 'porte',
  writePermission: W,
  columns: [
    { key: 'code', label: 'Porte', strong: true },
    { key: 'terminalCode', label: 'Terminal' },
    { key: 'typePorte', label: 'Type', labels: TYPE_ACCES },
    ETAT_COLUMN,
  ],
  fields: [
    CODE_FIELD,
    TERMINAL_FIELD,
    {
      key: 'typePorte',
      label: 'Type',
      type: 'select',
      options: enumOptions(TYPE_ACCES),
      default: 'CONTACT',
    },
    STATUT_RESSOURCE_FIELD,
  ],
  filters: [{ key: 'terminalId', label: 'Terminal', optionsUrl: '/operations/terminaux' }],
};

/** Gate, counter and carousel assignments share the same screen. */
function affectationVol(
  title: string,
  endpoint: string,
  ressource: string,
  ressourceUrl: string,
  defaut: string,
): CrudConfig {
  return {
    title,
    subtitle:
      'Deux vols ne peuvent pas utiliser la même ressource sur des créneaux qui se chevauchent.',
    endpoint,
    entityLabel: 'affectation',
    writePermission: W,
    initialFilters: () => ({ date: aujourdhui() }),
    columns: [
      { key: 'ressourceCode', label: ressource, strong: true },
      { key: 'volNumero', label: 'Vol' },
      { key: 'volDepart', label: 'Départ du vol', format: 'datetime' },
      { key: 'debut', label: 'Début', format: 'datetime' },
      { key: 'fin', label: 'Fin', format: 'datetime' },
    ],
    fields: [
      VOL_FIELD,
      {
        key: 'ressourceId',
        label: ressource,
        type: 'select',
        required: true,
        optionsUrl: ressourceUrl,
      },
      { key: 'debut', label: 'Début', type: 'datetime', hint: `Vide : ${defaut}.` },
      { key: 'fin', label: 'Fin', type: 'datetime' },
    ],
    filters: [
      { key: 'date', label: 'Jour', type: 'date' },
      { key: 'ressourceId', label: ressource, optionsUrl: ressourceUrl },
    ],
  };
}

export const AFFECTATIONS_PORTES = affectationVol(
  'Affectation des portes',
  '/operations/affectations-portes',
  'Porte',
  '/operations/portes',
  '60 min avant le départ jusqu’au départ',
);

export const POSTES: CrudConfig = {
  title: 'Postes de stationnement',
  endpoint: '/operations/postes',
  entityLabel: 'poste',
  writePermission: W,
  columns: [
    { key: 'code', label: 'Poste', strong: true },
    { key: 'terminalCode', label: 'Terminal' },
    { key: 'typePoste', label: 'Type', labels: TYPE_ACCES },
    ETAT_COLUMN,
  ],
  fields: [
    CODE_FIELD,
    { ...TERMINAL_FIELD, required: false, hint: 'Vide pour un poste au large.' },
    {
      key: 'typePoste',
      label: 'Type',
      type: 'select',
      options: enumOptions(TYPE_ACCES),
      default: 'CONTACT',
    },
    STATUT_RESSOURCE_FIELD,
  ],
};

export const STATIONNEMENTS: CrudConfig = {
  title: 'Stationnement des avions',
  subtitle: 'Un poste reçoit un seul avion à la fois ; un avion est sur un seul poste à la fois.',
  endpoint: '/operations/affectations-stationnement',
  entityLabel: 'stationnement',
  writePermission: W,
  columns: [
    { key: 'posteCode', label: 'Poste', strong: true },
    { key: 'avionImmatriculation', label: 'Avion' },
    { key: 'volNumero', label: 'Vol' },
    { key: 'debut', label: 'Début', format: 'datetime' },
    { key: 'fin', label: 'Fin', format: 'datetime' },
  ],
  fields: [
    {
      key: 'posteId',
      label: 'Poste',
      type: 'select',
      required: true,
      optionsUrl: '/operations/postes',
    },
    AVION_FIELD,
    { ...VOL_FIELD, required: false, hint: 'Facultatif : vol assuré par cet avion.' },
    DEBUT_FIELD,
    FIN_FIELD,
  ],
  filters: [{ key: 'posteId', label: 'Poste', optionsUrl: '/operations/postes' }],
};

// ---------- terminals, hangars, counters, carousels ----------

export const TERMINAUX: CrudConfig = {
  title: 'Terminaux',
  endpoint: '/operations/terminaux',
  entityLabel: 'terminal',
  writePermission: W,
  columns: [
    { key: 'code', label: 'Code', strong: true },
    { key: 'nom', label: 'Nom' },
    { key: 'capacitePassagersHeure', label: 'Passagers / heure', format: 'number' },
    { key: 'actif', label: 'Actif', format: 'bool' },
  ],
  fields: [
    CODE_FIELD,
    { key: 'nom', label: 'Nom', type: 'text', required: true, maxLength: 80 },
    { key: 'capacitePassagersHeure', label: 'Passagers par heure', type: 'number', min: 1 },
    ACTIF_FIELD,
  ],
};

export const HANGARS: CrudConfig = {
  title: 'Hangars',
  endpoint: '/operations/hangars',
  entityLabel: 'hangar',
  writePermission: W,
  columns: [
    { key: 'code', label: 'Code', strong: true },
    { key: 'nom', label: 'Nom' },
    { key: 'capaciteAvions', label: 'Capacité (avions)', format: 'number' },
    ETAT_COLUMN,
  ],
  fields: [
    CODE_FIELD,
    { key: 'nom', label: 'Nom', type: 'text', required: true, maxLength: 80 },
    {
      key: 'capaciteAvions',
      label: "Capacité (nombre d'avions)",
      type: 'number',
      required: true,
      min: 1,
    },
    STATUT_RESSOURCE_FIELD,
  ],
};

export const AFFECTATIONS_HANGARS: CrudConfig = {
  title: 'Avions en hangar',
  subtitle: 'Le nombre d’avions présents ne dépasse jamais la capacité du hangar.',
  endpoint: '/operations/affectations-hangars',
  entityLabel: 'séjour',
  writePermission: W,
  columns: [
    { key: 'hangarCode', label: 'Hangar', strong: true },
    { key: 'avionImmatriculation', label: 'Avion' },
    { key: 'debut', label: 'Entrée', format: 'datetime' },
    { key: 'fin', label: 'Sortie', format: 'datetime' },
    { key: 'motif', label: 'Motif' },
  ],
  fields: [
    {
      key: 'hangarId',
      label: 'Hangar',
      type: 'select',
      required: true,
      optionsUrl: '/operations/hangars',
    },
    AVION_FIELD,
    { ...DEBUT_FIELD, label: 'Entrée' },
    { ...FIN_FIELD, label: 'Sortie' },
    { key: 'motif', label: 'Motif', type: 'text', maxLength: 150 },
  ],
};

function equipementTerminal(title: string, endpoint: string, entityLabel: string): CrudConfig {
  return {
    title,
    endpoint,
    entityLabel,
    writePermission: W,
    columns: [
      { key: 'code', label: 'Code', strong: true },
      { key: 'terminalCode', label: 'Terminal' },
      ETAT_COLUMN,
    ],
    fields: [CODE_FIELD, TERMINAL_FIELD, STATUT_RESSOURCE_FIELD],
  };
}

export const COMPTOIRS = equipementTerminal(
  "Comptoirs d'enregistrement",
  '/operations/comptoirs',
  'comptoir',
);
export const CARROUSELS = equipementTerminal(
  'Carrousels à bagages',
  '/operations/carrousels',
  'carrousel',
);

export const AFFECTATIONS_COMPTOIRS = affectationVol(
  'Ouverture des comptoirs',
  '/operations/affectations-comptoirs',
  'Comptoir',
  '/operations/comptoirs',
  'de 3 h à 45 min avant le départ',
);
export const AFFECTATIONS_CARROUSELS = affectationVol(
  'Affectation des carrousels',
  '/operations/affectations-carrousels',
  'Carrousel',
  '/operations/carrousels',
  "de l'arrivée à 45 min après",
);

// ---------- ground handling ----------

export const SOCIETES_HANDLING: CrudConfig = {
  title: "Sociétés d'assistance au sol",
  endpoint: '/operations/societes-handling',
  entityLabel: 'société',
  writePermission: W,
  columns: [
    { key: 'code', label: 'Code', strong: true },
    { key: 'nom', label: 'Nom' },
    { key: 'telephone', label: 'Téléphone' },
    { key: 'email', label: 'Email' },
    { key: 'actif', label: 'Active', format: 'bool' },
  ],
  fields: [
    CODE_FIELD,
    { key: 'nom', label: 'Nom', type: 'text', required: true, maxLength: 100 },
    { key: 'telephone', label: 'Téléphone', type: 'text', maxLength: 20 },
    { key: 'email', label: 'Email', type: 'email', maxLength: 150 },
    ACTIF_FIELD,
  ],
};

export const ENGINS: CrudConfig = {
  title: 'Engins de piste',
  endpoint: '/operations/engins',
  entityLabel: 'engin',
  writePermission: W,
  columns: [
    { key: 'code', label: 'Code', strong: true },
    { key: 'typeEngin', label: 'Type', labels: TYPE_ENGIN },
    { key: 'societeNom', label: 'Société' },
    ETAT_COLUMN,
  ],
  fields: [
    CODE_FIELD,
    {
      key: 'typeEngin',
      label: 'Type',
      type: 'select',
      required: true,
      options: enumOptions(TYPE_ENGIN),
    },
    {
      key: 'societeId',
      label: 'Société',
      type: 'select',
      optionsUrl: '/operations/societes-handling',
    },
    STATUT_RESSOURCE_FIELD,
  ],
};

export const TACHES_SOL: CrudConfig = {
  title: 'Tâches au sol',
  subtitle: "Pendant l'escale ; un engin ne fait pas deux tâches en même temps.",
  endpoint: '/operations/taches-sol',
  entityLabel: 'tâche',
  writePermission: W,
  columns: [
    { key: 'avionImmatriculation', label: 'Avion', strong: true },
    { key: 'typeTache', label: 'Tâche', labels: TYPE_TACHE },
    { key: 'societeNom', label: 'Société' },
    { key: 'enginCode', label: 'Engin' },
    { key: 'debutPrevu', label: 'Début', format: 'datetime' },
    { key: 'finPrevue', label: 'Fin', format: 'datetime' },
    {
      key: 'statut',
      label: 'Statut',
      format: 'badge',
      labels: STATUT_TACHE,
      badges: STATUT_TACHE_BADGE,
    },
  ],
  fields: [
    {
      key: 'escaleId',
      label: 'Escale',
      type: 'select',
      required: true,
      optionsUrl: '/operations/escales',
    },
    {
      key: 'typeTache',
      label: 'Tâche',
      type: 'select',
      required: true,
      options: enumOptions(TYPE_TACHE),
    },
    {
      key: 'societeId',
      label: 'Société',
      type: 'select',
      required: true,
      optionsUrl: '/operations/societes-handling',
    },
    {
      key: 'enginId',
      label: 'Engin',
      type: 'select',
      optionsUrl: '/operations/engins',
    },
    { key: 'debutPrevu', label: 'Début prévu', type: 'datetime', required: true },
    { key: 'finPrevue', label: 'Fin prévue', type: 'datetime', required: true },
  ],
  filters: [
    { key: 'escaleId', label: 'Escale', optionsUrl: '/operations/escales' },
    { key: 'statut', label: 'Statut', options: enumOptions(STATUT_TACHE) },
  ],
  actions: [changementStatut(STATUT_TACHE, ['TERMINEE', 'ANNULEE'])],
};

// ---------- crews ----------

export const MEMBRES_EQUIPAGE: CrudConfig = {
  title: "Membres d'équipage",
  endpoint: '/operations/membres-equipage',
  entityLabel: 'membre',
  writePermission: W,
  searchPlaceholder: 'Nom, matricule…',
  columns: [
    { key: 'matricule', label: 'Matricule', strong: true },
    { key: 'nomComplet', label: 'Nom' },
    { key: 'fonction', label: 'Fonction', labels: FONCTION_EQUIPAGE },
    { key: 'compagnieNom', label: 'Compagnie' },
    { key: 'numeroLicence', label: 'Licence' },
    { key: 'actif', label: 'Actif', format: 'bool' },
  ],
  fields: [
    { key: 'matricule', label: 'Matricule', type: 'text', required: true, maxLength: 20 },
    { key: 'prenom', label: 'Prénom', type: 'text', required: true, maxLength: 80 },
    { key: 'nom', label: 'Nom', type: 'text', required: true, maxLength: 80 },
    {
      key: 'fonction',
      label: 'Fonction',
      type: 'select',
      required: true,
      options: enumOptions(FONCTION_EQUIPAGE),
    },
    COMPAGNIE_FIELD,
    { key: 'numeroLicence', label: 'Numéro de licence', type: 'text', maxLength: 30 },
    ACTIF_FIELD,
  ],
  filters: [{ key: 'compagnieId', label: 'Compagnie', optionsUrl: '/operations/compagnies' }],
};

export const EQUIPAGES: CrudConfig = {
  title: 'Équipages des vols',
  subtitle: 'Même compagnie que le vol ; un membre ne vole pas sur deux vols en même temps.',
  endpoint: '/operations/equipages',
  entityLabel: 'affectation',
  writePermission: W,
  canEdit: false,
  columns: [
    { key: 'volNumero', label: 'Vol', strong: true },
    { key: 'volDepart', label: 'Départ', format: 'datetime' },
    { key: 'membreNom', label: 'Membre' },
    { key: 'fonction', label: 'Fonction', labels: FONCTION_EQUIPAGE },
  ],
  fields: [
    VOL_FIELD,
    {
      key: 'membreId',
      label: 'Membre',
      type: 'select',
      required: true,
      optionsUrl: '/operations/membres-equipage',
      optionLabel: (m) =>
        `${m['nomComplet']} (${FONCTION_EQUIPAGE[m['fonction'] as keyof typeof FONCTION_EQUIPAGE]})`,
    },
  ],
  filters: [{ key: 'volId', label: 'Vol', optionsUrl: '/operations/vols', optionLabel: volLabel }],
};

// ---------- turnarounds ----------

export const ESCALES: CrudConfig = {
  title: 'Escales',
  subtitle: "Temps passé au sol par un avion entre un vol d'arrivée et un vol de départ.",
  endpoint: '/operations/escales',
  entityLabel: 'escale',
  writePermission: W,
  columns: [
    { key: 'avionImmatriculation', label: 'Avion', strong: true },
    { key: 'volArriveeNumero', label: 'Vol arrivée' },
    { key: 'volDepartNumero', label: 'Vol départ' },
    { key: 'posteCode', label: 'Poste' },
    { key: 'arriveePrevue', label: 'Arrivée', format: 'datetime' },
    { key: 'departPrevu', label: 'Départ', format: 'datetime' },
    {
      key: 'statut',
      label: 'Statut',
      format: 'badge',
      labels: STATUT_ESCALE,
      badges: STATUT_ESCALE_BADGE,
    },
  ],
  fields: [
    AVION_FIELD,
    {
      ...VOL_FIELD,
      key: 'volArriveeId',
      label: "Vol d'arrivée",
      required: false,
    },
    { ...VOL_FIELD, key: 'volDepartId', label: 'Vol de départ', required: false },
    { key: 'posteId', label: 'Poste', type: 'select', optionsUrl: '/operations/postes' },
    { key: 'arriveePrevue', label: 'Arrivée prévue', type: 'datetime', required: true },
    { key: 'departPrevu', label: 'Départ prévu', type: 'datetime', required: true },
  ],
  filters: [{ key: 'statut', label: 'Statut', options: enumOptions(STATUT_ESCALE) }],
  actions: [changementStatut(STATUT_ESCALE, ['TERMINEE', 'ANNULEE'])],
  links: [
    {
      label: 'Contrôles',
      route: () => '/operations/escales/controles',
      queryParams: (r) => ({ escaleId: r.id }),
    },
    {
      label: 'Tâches',
      route: () => '/operations/assistance-sol/taches',
      queryParams: (r) => ({ escaleId: r.id }),
    },
  ],
};

export const CONTROLES_ESCALE: CrudConfig = {
  title: "Contrôles d'escale",
  subtitle: 'Un contrôle non conforme doit décrire le problème.',
  endpoint: '/operations/controles-escale',
  entityLabel: 'contrôle',
  writePermission: W,
  columns: [
    { key: 'avionImmatriculation', label: 'Avion', strong: true },
    { key: 'typeControle', label: 'Contrôle', labels: TYPE_CONTROLE },
    {
      key: 'resultat',
      label: 'Résultat',
      format: 'badge',
      labels: RESULTAT_CONTROLE,
      badges: RESULTAT_CONTROLE_BADGE,
    },
    { key: 'dateControle', label: 'Date', format: 'datetime' },
    { key: 'controleur', label: 'Contrôleur' },
    { key: 'commentaire', label: 'Commentaire' },
  ],
  fields: [
    {
      key: 'escaleId',
      label: 'Escale',
      type: 'select',
      required: true,
      optionsUrl: '/operations/escales',
    },
    {
      key: 'typeControle',
      label: 'Contrôle',
      type: 'select',
      required: true,
      options: enumOptions(TYPE_CONTROLE),
    },
    {
      key: 'resultat',
      label: 'Résultat',
      type: 'select',
      required: true,
      options: enumOptions(RESULTAT_CONTROLE),
    },
    { key: 'dateControle', label: 'Date', type: 'datetime', required: true },
    { key: 'controleur', label: 'Contrôleur', type: 'text', required: true, maxLength: 100 },
    { key: 'commentaire', label: 'Commentaire', type: 'textarea', maxLength: 500 },
  ],
  filters: [{ key: 'escaleId', label: 'Escale', optionsUrl: '/operations/escales' }],
};
