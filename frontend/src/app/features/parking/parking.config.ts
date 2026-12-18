import { CrudConfig, CrudField, Row, enumOptions } from '../../shared/crud/crud.model';

/**
 * Screens of the "Parking, transports et location" module.
 * Endpoints: backend package com.airport.parking (/api/parking, /api/transports, /api/location).
 * Writing needs the PARKING_GERER permission.
 */

const W = 'PARKING_GERER' as const;

// ---------- labels ----------

export const TYPE_PARKING = {
  MINUTE: 'Dépose-minute',
  COURTE_DUREE: 'Courte durée',
  LONGUE_DUREE: 'Longue durée',
  PERSONNEL: 'Personnel',
};
export const TYPE_PLACE = {
  STANDARD: 'Standard',
  PMR: 'PMR',
  ELECTRIQUE: 'Électrique',
  MOTO: 'Moto',
};
const STATUT_RESERVATION = { CONFIRMEE: 'Confirmée', ANNULEE: 'Annulée', TERMINEE: 'Terminée' };
const STATUT_RESERVATION_BADGE = {
  CONFIRMEE: 'badge-success',
  ANNULEE: 'badge-neutral',
  TERMINEE: 'badge-info',
};
const STATUT_SESSION = { EN_COURS: 'Dans le parking', TERMINEE: 'Sorti' };
const STATUT_SESSION_BADGE = { EN_COURS: 'badge-info', TERMINEE: 'badge-neutral' };
const TYPE_PRESTATION = { TAXI: 'Taxi', BUS: 'Bus', NAVETTE: 'Navette', VTC: 'VTC' };
const TYPE_VEHICULE = { BERLINE: 'Berline', VAN: 'Van', MINIBUS: 'Minibus', BUS: 'Bus' };
const STATUT_VEHICULE = {
  DISPONIBLE: 'Disponible',
  EN_MAINTENANCE: 'En maintenance',
  RETIRE: 'Retiré',
};
const STATUT_VEHICULE_BADGE = {
  DISPONIBLE: 'badge-success',
  EN_MAINTENANCE: 'badge-warning',
  RETIRE: 'badge-neutral',
};
const TYPE_ARRET = { TERMINAL: 'Terminal', PARKING: 'Parking', HOTEL: 'Hôtel', VILLE: 'Ville' };
const STATUT_COURSE = {
  PLANIFIEE: 'Planifiée',
  EN_COURS: 'En cours',
  TERMINEE: 'Terminée',
  ANNULEE: 'Annulée',
};
const STATUT_COURSE_BADGE = {
  PLANIFIEE: 'badge-info',
  EN_COURS: 'badge-warning',
  TERMINEE: 'badge-success',
  ANNULEE: 'badge-neutral',
};
const TYPE_DEMANDE = { TAXI: 'Taxi', VTC: 'VTC', NAVETTE: 'Navette', PMR: 'Transport PMR' };
const STATUT_DEMANDE = {
  NOUVELLE: 'Nouvelle',
  ACCEPTEE: 'Acceptée',
  REFUSEE: 'Refusée',
  TERMINEE: 'Terminée',
};
const STATUT_DEMANDE_BADGE = {
  NOUVELLE: 'badge-warning',
  ACCEPTEE: 'badge-info',
  REFUSEE: 'badge-neutral',
  TERMINEE: 'badge-success',
};
const CATEGORIE_LOCATION = {
  ECONOMIQUE: 'Économique',
  COMPACTE: 'Compacte',
  BERLINE: 'Berline',
  SUV: 'SUV',
  UTILITAIRE: 'Utilitaire',
};
const STATUT_LOCATION = {
  CONFIRMEE: 'Confirmée',
  EN_COURS: 'En cours',
  TERMINEE: 'Terminée',
  ANNULEE: 'Annulée',
};
const STATUT_LOCATION_BADGE = {
  CONFIRMEE: 'badge-info',
  EN_COURS: 'badge-warning',
  TERMINEE: 'badge-success',
  ANNULEE: 'badge-neutral',
};

// ---------- reusable fields ----------

const IMMATRICULATION: CrudField = {
  key: 'immatriculation',
  label: 'Immatriculation',
  type: 'text',
  required: true,
  pattern: /^[A-Za-z0-9 -]{4,15}$/,
  patternMessage: 'Lettres, chiffres, espaces et tirets (4 à 15).',
};
const PARKING_FIELD: CrudField = {
  key: 'parkingId',
  label: 'Parking',
  type: 'select',
  required: true,
  optionsUrl: '/parking/parkings',
};
const PRESTATAIRE_FIELD: CrudField = {
  key: 'prestataireId',
  label: 'Prestataire',
  type: 'select',
  required: true,
  optionsUrl: '/transports/prestataires',
};
const ACTIF: CrudField = { key: 'actif', label: 'Actif', type: 'checkbox', default: true };

// ===================== car parks =====================

export const SESSIONS: CrudConfig = {
  title: 'Entrées et sorties',
  subtitle:
    'Un véhicule ne peut pas entrer deux fois ; à la sortie, les frais sont calculés selon le tarif (simulation).',
  endpoint: '/parking/sessions',
  entityLabel: 'entrée',
  writePermission: W,
  dashboardEndpoint: '/parking/tableau-de-bord',
  initialFilters: () => ({ statut: 'EN_COURS' }),
  canEdit: false,
  canDelete: false,
  searchPlaceholder: 'Ticket ou immatriculation',
  columns: [
    { key: 'ticket', label: 'Ticket', strong: true },
    { key: 'immatriculation', label: 'Véhicule' },
    { key: 'parkingCode', label: 'Parking' },
    { key: 'placeNumero', label: 'Place' },
    { key: 'reservationReference', label: 'Réservation' },
    { key: 'entree', label: 'Entrée', format: 'datetime' },
    { key: 'sortie', label: 'Sortie', format: 'datetime' },
    { key: 'montant', label: 'Montant', format: 'money' },
    {
      key: 'statut',
      label: 'État',
      format: 'badge',
      labels: STATUT_SESSION,
      badges: STATUT_SESSION_BADGE,
    },
  ],
  fields: [
    PARKING_FIELD,
    IMMATRICULATION,
    {
      key: 'placeId',
      label: 'Place',
      type: 'select',
      optionsUrl: '/parking/places',
      hint: 'Facultatif.',
    },
    {
      key: 'referenceReservation',
      label: 'Référence de réservation',
      type: 'text',
      maxLength: 8,
      hint: 'Si le client a réservé : la place réservée est utilisée.',
    },
  ],
  filters: [
    { key: 'statut', label: 'État', options: enumOptions(STATUT_SESSION) },
    { key: 'parkingId', label: 'Parking', optionsUrl: '/parking/parkings' },
  ],
  actions: [
    {
      label: 'Sortie',
      path: (r) => `${r.id}/sortie`,
      visible: (r) => r['statut'] === 'EN_COURS',
      confirm: 'Enregistrer la sortie maintenant et calculer les frais ?',
      success: 'Sortie enregistrée',
    },
  ],
};

export const RESERVATIONS_PARKING: CrudConfig = {
  title: 'Réservations de places',
  subtitle: 'Une place n’est jamais réservée deux fois sur des périodes qui se chevauchent.',
  endpoint: '/parking/reservations',
  entityLabel: 'réservation',
  writePermission: W,
  searchPlaceholder: 'Référence, client, immatriculation…',
  canEdit: (r) => r['statut'] === 'CONFIRMEE',
  canDelete: false,
  columns: [
    { key: 'reference', label: 'Référence', strong: true },
    { key: 'placeLibelle', label: 'Place' },
    { key: 'clientNom', label: 'Client' },
    { key: 'immatriculation', label: 'Véhicule' },
    { key: 'debut', label: 'Début', format: 'datetime' },
    { key: 'fin', label: 'Fin', format: 'datetime' },
    { key: 'montantEstime', label: 'Estimation', format: 'money' },
    {
      key: 'statut',
      label: 'Statut',
      format: 'badge',
      labels: STATUT_RESERVATION,
      badges: STATUT_RESERVATION_BADGE,
    },
  ],
  fields: [
    {
      key: 'placeId',
      label: 'Place',
      type: 'select',
      required: true,
      optionsUrl: '/parking/places',
    },
    { key: 'clientNom', label: 'Nom du client', type: 'text', required: true, maxLength: 120 },
    { key: 'clientEmail', label: 'Email', type: 'email', required: true, maxLength: 150 },
    IMMATRICULATION,
    { key: 'debut', label: 'Début', type: 'datetime', required: true },
    { key: 'fin', label: 'Fin', type: 'datetime', required: true },
  ],
  filters: [{ key: 'statut', label: 'Statut', options: enumOptions(STATUT_RESERVATION) }],
  actions: [
    {
      label: 'Annuler',
      path: (r) => `${r.id}/annulation`,
      visible: (r) => r['statut'] === 'CONFIRMEE',
      confirm: 'La place sera libérée.',
      danger: true,
      success: 'Réservation annulée',
    },
  ],
};

export const PARKINGS: CrudConfig = {
  title: 'Parkings',
  endpoint: '/parking/parkings',
  entityLabel: 'parking',
  writePermission: W,
  columns: [
    { key: 'code', label: 'Code', strong: true },
    { key: 'nom', label: 'Nom' },
    { key: 'typeParking', label: 'Type', labels: TYPE_PARKING },
    { key: 'capacite', label: 'Capacité', format: 'number' },
    { key: 'occupation', label: 'Véhicules garés', format: 'number' },
    { key: 'couvert', label: 'Couvert', format: 'bool' },
    { key: 'actif', label: 'Ouvert', format: 'bool' },
  ],
  fields: [
    { key: 'code', label: 'Code', type: 'text', required: true, maxLength: 10 },
    { key: 'nom', label: 'Nom', type: 'text', required: true, maxLength: 100 },
    {
      key: 'typeParking',
      label: 'Type',
      type: 'select',
      required: true,
      options: enumOptions(TYPE_PARKING),
    },
    { key: 'capacite', label: 'Capacité', type: 'number', required: true, min: 1 },
    { key: 'couvert', label: 'Couvert', type: 'checkbox' },
    { ...ACTIF, label: 'Ouvert' },
  ],
};

export const PLACES: CrudConfig = {
  title: 'Places numérotées',
  endpoint: '/parking/places',
  entityLabel: 'place',
  writePermission: W,
  columns: [
    { key: 'parkingCode', label: 'Parking', strong: true },
    { key: 'numero', label: 'Numéro' },
    { key: 'typePlace', label: 'Type', labels: TYPE_PLACE },
    { key: 'active', label: 'En service', format: 'bool' },
  ],
  fields: [
    PARKING_FIELD,
    { key: 'numero', label: 'Numéro', type: 'text', required: true, maxLength: 10 },
    {
      key: 'typePlace',
      label: 'Type',
      type: 'select',
      options: enumOptions(TYPE_PLACE),
      default: 'STANDARD',
    },
    { key: 'active', label: 'En service', type: 'checkbox', default: true },
  ],
  filters: [{ key: 'parkingId', label: 'Parking', optionsUrl: '/parking/parkings' }],
};

export const TARIFS: CrudConfig = {
  title: 'Tarifs',
  subtitle:
    'Franchise gratuite, puis prix par heure commencée, avec un plafond par jour. Un seul tarif par parking et par date.',
  endpoint: '/parking/tarifs',
  entityLabel: 'tarif',
  writePermission: W,
  columns: [
    { key: 'parkingCode', label: 'Parking', strong: true },
    { key: 'libelle', label: 'Libellé' },
    { key: 'franchiseMinutes', label: 'Franchise (min)', format: 'number' },
    { key: 'prixHeure', label: 'Prix / heure', format: 'money' },
    { key: 'plafondJour', label: 'Plafond / jour', format: 'money' },
    { key: 'dateDebut', label: 'Du', format: 'date' },
    { key: 'dateFin', label: 'Au', format: 'date' },
  ],
  fields: [
    PARKING_FIELD,
    { key: 'libelle', label: 'Libellé', type: 'text', required: true, maxLength: 100 },
    {
      key: 'franchiseMinutes',
      label: 'Franchise (minutes gratuites)',
      type: 'number',
      required: true,
      min: 0,
      default: 15,
    },
    {
      key: 'prixHeure',
      label: 'Prix par heure (DT)',
      type: 'number',
      required: true,
      min: 0,
      step: 0.001,
    },
    {
      key: 'plafondJour',
      label: 'Plafond par jour (DT)',
      type: 'number',
      required: true,
      min: 0,
      step: 0.001,
    },
    { key: 'dateDebut', label: 'Valable du', type: 'date', required: true },
    { key: 'dateFin', label: 'Au (vide = sans fin)', type: 'date' },
  ],
};

// ===================== shuttles and transport =====================

/** "L1 29/11 08:00 (12 places réservées)" in the trip selects. */
function courseLabel(c: Row): string {
  const depart = String(c['departPrevu'] ?? '');
  return `${c['ligneCode']} ${depart.slice(8, 10)}/${depart.slice(5, 7)} ${depart.slice(11, 16)}`;
}

export const COURSES: CrudConfig = {
  title: 'Courses de navette',
  subtitle: 'Un véhicule ou un conducteur ne fait jamais deux courses qui se chevauchent.',
  endpoint: '/transports/courses',
  entityLabel: 'course',
  writePermission: W,
  canEdit: (r) => r['statut'] === 'PLANIFIEE',
  columns: [
    { key: 'ligneCode', label: 'Ligne', strong: true },
    { key: 'departPrevu', label: 'Départ', format: 'datetime' },
    { key: 'arriveePrevue', label: 'Arrivée', format: 'datetime' },
    { key: 'vehiculeImmatriculation', label: 'Véhicule' },
    { key: 'conducteurNom', label: 'Conducteur' },
    {
      key: 'places',
      label: 'Places',
      value: (r) => `${r['placesReservees']} / ${r['capacite']}`,
    },
    {
      key: 'statut',
      label: 'Statut',
      format: 'badge',
      labels: STATUT_COURSE,
      badges: STATUT_COURSE_BADGE,
    },
  ],
  fields: [
    {
      key: 'ligneId',
      label: 'Ligne',
      type: 'select',
      required: true,
      optionsUrl: '/transports/lignes',
    },
    {
      key: 'vehiculeId',
      label: 'Véhicule',
      type: 'select',
      required: true,
      optionsUrl: '/transports/vehicules',
      optionLabel: (v) => `${v['immatriculation']} (${v['capacite']} places)`,
    },
    {
      key: 'conducteurId',
      label: 'Conducteur',
      type: 'select',
      required: true,
      optionsUrl: '/transports/conducteurs',
      optionLabel: (c) => String(c['nomComplet']),
    },
    { key: 'departPrevu', label: 'Départ', type: 'datetime', required: true },
    { key: 'arriveePrevue', label: 'Arrivée', type: 'datetime', required: true },
  ],
  filters: [
    { key: 'date', label: 'Jour', type: 'date' },
    { key: 'ligneId', label: 'Ligne', optionsUrl: '/transports/lignes' },
    { key: 'statut', label: 'Statut', options: enumOptions(STATUT_COURSE) },
  ],
  actions: [
    {
      label: 'Statut',
      path: (r) => `${r.id}/statut`,
      visible: (r) => r['statut'] === 'PLANIFIEE' || r['statut'] === 'EN_COURS',
      fields: [
        {
          key: 'statut',
          label: 'Nouveau statut',
          type: 'select',
          required: true,
          options: enumOptions(STATUT_COURSE),
        },
      ],
      success: 'Statut mis à jour',
    },
  ],
  links: [
    {
      label: 'Réservations',
      route: () => '/parking/navettes/reservations',
      queryParams: (r) => ({ courseId: r.id }),
    },
  ],
};

export const RESERVATIONS_NAVETTE: CrudConfig = {
  title: 'Réservations de navette',
  subtitle:
    'La montée est avant la descente sur la ligne ; jamais plus de passagers que de places.',
  endpoint: '/transports/reservations-navette',
  entityLabel: 'réservation',
  writePermission: W,
  canEdit: (r) => r['statut'] === 'CONFIRMEE',
  canDelete: false,
  columns: [
    { key: 'courseLibelle', label: 'Course', strong: true },
    { key: 'passagerNom', label: 'Passager' },
    { key: 'nombrePlaces', label: 'Places', format: 'number' },
    { key: 'arretMontee', label: 'Montée' },
    { key: 'arretDescente', label: 'Descente' },
    {
      key: 'statut',
      label: 'Statut',
      format: 'badge',
      labels: STATUT_RESERVATION,
      badges: STATUT_RESERVATION_BADGE,
    },
  ],
  fields: [
    {
      key: 'courseId',
      label: 'Course',
      type: 'select',
      required: true,
      optionsUrl: '/transports/courses',
      optionLabel: courseLabel,
    },
    { key: 'passagerNom', label: 'Passager', type: 'text', required: true, maxLength: 120 },
    { key: 'passagerEmail', label: 'Email', type: 'email', maxLength: 150 },
    { key: 'nombrePlaces', label: 'Places', type: 'number', required: true, min: 1, default: 1 },
    {
      key: 'arretMonteeId',
      label: 'Arrêt de montée',
      type: 'select',
      required: true,
      optionsUrl: '/transports/arrets',
    },
    {
      key: 'arretDescenteId',
      label: 'Arrêt de descente',
      type: 'select',
      required: true,
      optionsUrl: '/transports/arrets',
    },
  ],
  filters: [
    {
      key: 'courseId',
      label: 'Course',
      optionsUrl: '/transports/courses',
      optionLabel: courseLabel,
    },
  ],
  actions: [
    {
      label: 'Annuler',
      path: (r) => `${r.id}/annulation`,
      visible: (r) => r['statut'] === 'CONFIRMEE',
      confirm: 'Les places seront libérées.',
      danger: true,
      success: 'Réservation annulée',
    },
  ],
};

export const LIGNES: CrudConfig = {
  title: 'Lignes de navette',
  endpoint: '/transports/lignes',
  entityLabel: 'ligne',
  writePermission: W,
  columns: [
    { key: 'code', label: 'Code', strong: true },
    { key: 'nom', label: 'Nom' },
    { key: 'frequenceMinutes', label: 'Fréquence (min)', format: 'number' },
    { key: 'actif', label: 'Active', format: 'bool' },
  ],
  fields: [
    { key: 'code', label: 'Code', type: 'text', required: true, maxLength: 10 },
    { key: 'nom', label: 'Nom', type: 'text', required: true, maxLength: 100 },
    {
      key: 'frequenceMinutes',
      label: 'Fréquence (minutes)',
      type: 'number',
      required: true,
      min: 1,
    },
    ACTIF,
  ],
  links: [
    {
      label: 'Arrêts',
      route: () => '/parking/navettes/arrets-lignes',
      queryParams: (r) => ({ ligneId: r.id }),
    },
  ],
};

export const ARRETS_LIGNES: CrudConfig = {
  title: 'Arrêts des lignes',
  subtitle: 'Ordre de passage et temps depuis le départ de la ligne.',
  endpoint: '/transports/arrets-lignes',
  entityLabel: 'arrêt',
  writePermission: W,
  columns: [
    { key: 'ligneCode', label: 'Ligne', strong: true },
    { key: 'ordre', label: 'Ordre', format: 'number' },
    { key: 'arretNom', label: 'Arrêt' },
    { key: 'minutesDepuisDepart', label: 'Minutes depuis le départ', format: 'number' },
  ],
  fields: [
    {
      key: 'ligneId',
      label: 'Ligne',
      type: 'select',
      required: true,
      optionsUrl: '/transports/lignes',
    },
    {
      key: 'arretId',
      label: 'Arrêt',
      type: 'select',
      required: true,
      optionsUrl: '/transports/arrets',
    },
    { key: 'ordre', label: 'Ordre', type: 'number', required: true, min: 1 },
    {
      key: 'minutesDepuisDepart',
      label: 'Minutes depuis le départ',
      type: 'number',
      required: true,
      min: 0,
      default: 0,
    },
  ],
  filters: [{ key: 'ligneId', label: 'Ligne', optionsUrl: '/transports/lignes' }],
};

export const ARRETS: CrudConfig = {
  title: 'Arrêts',
  endpoint: '/transports/arrets',
  entityLabel: 'arrêt',
  writePermission: W,
  columns: [
    { key: 'code', label: 'Code', strong: true },
    { key: 'nom', label: 'Nom' },
    { key: 'typeArret', label: 'Type', labels: TYPE_ARRET },
    { key: 'adresse', label: 'Adresse' },
  ],
  fields: [
    { key: 'code', label: 'Code', type: 'text', required: true, maxLength: 10 },
    { key: 'nom', label: 'Nom', type: 'text', required: true, maxLength: 100 },
    {
      key: 'typeArret',
      label: 'Type',
      type: 'select',
      required: true,
      options: enumOptions(TYPE_ARRET),
    },
    { key: 'adresse', label: 'Adresse', type: 'text', maxLength: 200 },
  ],
};

export const DEMANDES: CrudConfig = {
  title: 'Demandes de transport',
  subtitle:
    'Accepter une demande = lui donner un véhicule et un conducteur libres sur le créneau, avec assez de places.',
  endpoint: '/transports/demandes',
  entityLabel: 'demande',
  writePermission: W,
  initialFilters: () => ({ statut: 'NOUVELLE' }),
  canEdit: (r) => r['statut'] === 'NOUVELLE',
  searchPlaceholder: 'Nom, destination…',
  columns: [
    { key: 'demandeurNom', label: 'Demandeur', strong: true },
    { key: 'typeTransport', label: 'Type', labels: TYPE_DEMANDE },
    { key: 'dateHeureSouhaitee', label: 'Quand', format: 'datetime' },
    { key: 'destination', label: 'Destination' },
    { key: 'nombrePassagers', label: 'Pass.', format: 'number' },
    { key: 'vehiculeImmatriculation', label: 'Véhicule' },
    { key: 'conducteurNom', label: 'Conducteur' },
    {
      key: 'statut',
      label: 'Statut',
      format: 'badge',
      labels: STATUT_DEMANDE,
      badges: STATUT_DEMANDE_BADGE,
    },
  ],
  fields: [
    { key: 'demandeurNom', label: 'Demandeur', type: 'text', required: true, maxLength: 120 },
    { key: 'demandeurTelephone', label: 'Téléphone', type: 'text', required: true, maxLength: 20 },
    {
      key: 'typeTransport',
      label: 'Type',
      type: 'select',
      required: true,
      options: enumOptions(TYPE_DEMANDE),
    },
    {
      key: 'adressePriseEnCharge',
      label: 'Prise en charge',
      type: 'text',
      required: true,
      maxLength: 200,
    },
    { key: 'destination', label: 'Destination', type: 'text', required: true, maxLength: 200 },
    { key: 'dateHeureSouhaitee', label: 'Date et heure', type: 'datetime', required: true },
    {
      key: 'dureeEstimeeMinutes',
      label: 'Durée estimée (min)',
      type: 'number',
      min: 1,
      default: 60,
    },
    { key: 'nombrePassagers', label: 'Passagers', type: 'number', min: 1, default: 1 },
    { key: 'commentaire', label: 'Commentaire', type: 'textarea', maxLength: 300 },
  ],
  filters: [{ key: 'statut', label: 'Statut', options: enumOptions(STATUT_DEMANDE) }],
  actions: [
    {
      label: 'Accepter',
      path: (r) => `${r.id}/acceptation`,
      visible: (r) => r['statut'] === 'NOUVELLE',
      fields: [
        {
          key: 'vehiculeId',
          label: 'Véhicule',
          type: 'select',
          required: true,
          optionsUrl: '/transports/vehicules',
          optionLabel: (v) => `${v['immatriculation']} (${v['capacite']} places)`,
        },
        {
          key: 'conducteurId',
          label: 'Conducteur',
          type: 'select',
          required: true,
          optionsUrl: '/transports/conducteurs',
          optionLabel: (c) => String(c['nomComplet']),
        },
      ],
      success: 'Demande acceptée',
    },
    {
      label: 'Refuser',
      path: (r) => `${r.id}/refus`,
      visible: (r) => r['statut'] === 'NOUVELLE',
      danger: true,
      fields: [
        {
          key: 'commentaire',
          label: 'Motif du refus',
          type: 'text',
          required: true,
          maxLength: 300,
        },
      ],
      success: 'Demande refusée',
    },
    {
      label: 'Terminée',
      path: (r) => `${r.id}/fin`,
      visible: (r) => r['statut'] === 'ACCEPTEE',
      confirm: 'La course a-t-elle bien été effectuée ?',
      success: 'Course terminée',
    },
  ],
};

export const VEHICULES_TRANSPORT: CrudConfig = {
  title: 'Véhicules de transport',
  endpoint: '/transports/vehicules',
  entityLabel: 'véhicule',
  writePermission: W,
  columns: [
    { key: 'immatriculation', label: 'Immatriculation', strong: true },
    { key: 'prestataireNom', label: 'Prestataire' },
    { key: 'typeVehicule', label: 'Type', labels: TYPE_VEHICULE },
    { key: 'capacite', label: 'Places', format: 'number' },
    {
      key: 'statut',
      label: 'État',
      format: 'badge',
      labels: STATUT_VEHICULE,
      badges: STATUT_VEHICULE_BADGE,
    },
  ],
  fields: [
    {
      key: 'immatriculation',
      label: 'Immatriculation',
      type: 'text',
      required: true,
      maxLength: 15,
    },
    PRESTATAIRE_FIELD,
    {
      key: 'typeVehicule',
      label: 'Type',
      type: 'select',
      required: true,
      options: enumOptions(TYPE_VEHICULE),
    },
    { key: 'capacite', label: 'Places', type: 'number', required: true, min: 1 },
    {
      key: 'statut',
      label: 'État',
      type: 'select',
      options: enumOptions(STATUT_VEHICULE),
      default: 'DISPONIBLE',
    },
  ],
};

export const CONDUCTEURS: CrudConfig = {
  title: 'Conducteurs',
  endpoint: '/transports/conducteurs',
  entityLabel: 'conducteur',
  writePermission: W,
  searchPlaceholder: 'Nom ou permis',
  columns: [
    { key: 'nomComplet', label: 'Nom', strong: true },
    { key: 'prestataireNom', label: 'Prestataire' },
    { key: 'numeroPermis', label: 'Permis' },
    { key: 'telephone', label: 'Téléphone' },
    { key: 'actif', label: 'Actif', format: 'bool' },
  ],
  fields: [
    PRESTATAIRE_FIELD,
    { key: 'prenom', label: 'Prénom', type: 'text', required: true, maxLength: 80 },
    { key: 'nom', label: 'Nom', type: 'text', required: true, maxLength: 80 },
    { key: 'numeroPermis', label: 'Numéro de permis', type: 'text', required: true, maxLength: 30 },
    { key: 'telephone', label: 'Téléphone', type: 'text', maxLength: 20 },
    ACTIF,
  ],
};

export const PRESTATAIRES: CrudConfig = {
  title: 'Prestataires de transport',
  endpoint: '/transports/prestataires',
  entityLabel: 'prestataire',
  writePermission: W,
  columns: [
    { key: 'nom', label: 'Nom', strong: true },
    { key: 'typePrestation', label: 'Type', labels: TYPE_PRESTATION },
    { key: 'telephone', label: 'Téléphone' },
    { key: 'email', label: 'Email' },
    { key: 'actif', label: 'Actif', format: 'bool' },
  ],
  fields: [
    { key: 'nom', label: 'Nom', type: 'text', required: true, maxLength: 100 },
    {
      key: 'typePrestation',
      label: 'Type',
      type: 'select',
      required: true,
      options: enumOptions(TYPE_PRESTATION),
    },
    { key: 'telephone', label: 'Téléphone', type: 'text', maxLength: 20 },
    { key: 'email', label: 'Email', type: 'email', maxLength: 150 },
    ACTIF,
  ],
};

// ===================== car rental =====================

export const LOCATIONS: CrudConfig = {
  title: 'Locations de véhicules',
  subtitle:
    'Pas deux locations du même véhicule sur la même période ; permis de plus de 2 ans ; prix = jours commencés × tarif.',
  endpoint: '/location/reservations',
  entityLabel: 'location',
  writePermission: W,
  canEdit: (r) => r['statut'] === 'CONFIRMEE',
  canDelete: false,
  searchPlaceholder: 'Référence, client, véhicule…',
  columns: [
    { key: 'reference', label: 'Référence', strong: true },
    { key: 'clientNom', label: 'Client' },
    { key: 'vehiculeLibelle', label: 'Véhicule' },
    { key: 'debut', label: 'Début', format: 'datetime' },
    { key: 'fin', label: 'Fin', format: 'datetime' },
    { key: 'montant', label: 'Montant', format: 'money' },
    {
      key: 'statut',
      label: 'Statut',
      format: 'badge',
      labels: STATUT_LOCATION,
      badges: STATUT_LOCATION_BADGE,
    },
  ],
  fields: [
    {
      key: 'clientId',
      label: 'Client',
      type: 'select',
      required: true,
      optionsUrl: '/location/clients',
      optionLabel: (c) => String(c['nomComplet']),
    },
    {
      key: 'vehiculeId',
      label: 'Véhicule',
      type: 'select',
      required: true,
      optionsUrl: '/location/vehicules',
      optionLabel: (v) => String(v['libelle']),
    },
    { key: 'debut', label: 'Début', type: 'datetime', required: true },
    { key: 'fin', label: 'Fin', type: 'datetime', required: true },
  ],
  filters: [{ key: 'statut', label: 'Statut', options: enumOptions(STATUT_LOCATION) }],
  actions: [
    {
      label: 'Statut',
      path: (r) => `${r.id}/statut`,
      visible: (r) => r['statut'] === 'CONFIRMEE' || r['statut'] === 'EN_COURS',
      fields: [
        {
          key: 'statut',
          label: 'Nouveau statut',
          type: 'select',
          required: true,
          options: enumOptions(STATUT_LOCATION),
        },
      ],
      success: 'Statut mis à jour',
    },
  ],
};

export const VEHICULES_LOCATION: CrudConfig = {
  title: 'Véhicules de location',
  endpoint: '/location/vehicules',
  entityLabel: 'véhicule',
  writePermission: W,
  columns: [
    { key: 'immatriculation', label: 'Immatriculation', strong: true },
    { key: 'marque', label: 'Marque' },
    { key: 'modele', label: 'Modèle' },
    { key: 'categorie', label: 'Catégorie', labels: CATEGORIE_LOCATION },
    { key: 'tarifJour', label: 'Tarif / jour', format: 'money' },
    { key: 'kilometrage', label: 'Km', format: 'number' },
    {
      key: 'statut',
      label: 'État',
      format: 'badge',
      labels: STATUT_VEHICULE,
      badges: STATUT_VEHICULE_BADGE,
    },
  ],
  fields: [
    {
      key: 'immatriculation',
      label: 'Immatriculation',
      type: 'text',
      required: true,
      maxLength: 15,
    },
    { key: 'marque', label: 'Marque', type: 'text', required: true, maxLength: 40 },
    { key: 'modele', label: 'Modèle', type: 'text', required: true, maxLength: 40 },
    {
      key: 'categorie',
      label: 'Catégorie',
      type: 'select',
      required: true,
      options: enumOptions(CATEGORIE_LOCATION),
    },
    {
      key: 'tarifJour',
      label: 'Tarif par jour (DT)',
      type: 'number',
      required: true,
      min: 0.001,
      step: 0.001,
    },
    { key: 'kilometrage', label: 'Kilométrage', type: 'number', min: 0, default: 0 },
    {
      key: 'statut',
      label: 'État',
      type: 'select',
      options: enumOptions(STATUT_VEHICULE),
      default: 'DISPONIBLE',
    },
  ],
};

export const CLIENTS_LOCATION: CrudConfig = {
  title: 'Clients de location',
  endpoint: '/location/clients',
  entityLabel: 'client',
  writePermission: W,
  searchPlaceholder: 'Nom, email…',
  columns: [
    { key: 'nomComplet', label: 'Nom', strong: true },
    { key: 'email', label: 'Email' },
    { key: 'telephone', label: 'Téléphone' },
    { key: 'numeroPermis', label: 'Permis' },
    { key: 'datePermis', label: 'Permis depuis', format: 'date' },
  ],
  fields: [
    { key: 'prenom', label: 'Prénom', type: 'text', required: true, maxLength: 80 },
    { key: 'nom', label: 'Nom', type: 'text', required: true, maxLength: 80 },
    { key: 'email', label: 'Email', type: 'email', required: true, maxLength: 150 },
    { key: 'telephone', label: 'Téléphone', type: 'text', maxLength: 20 },
    { key: 'numeroPermis', label: 'Numéro de permis', type: 'text', required: true, maxLength: 30 },
    { key: 'datePermis', label: 'Date du permis', type: 'date', required: true },
  ],
};
