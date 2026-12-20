/**
 * Readable labels and badge colours of the operations codes
 * (Java enums of com.airport.operations.entity).
 */

export const STATUT_VOL = {
  PROGRAMME: 'Programmé',
  EMBARQUEMENT: 'Embarquement',
  RETARDE: 'Retardé',
  PARTI: 'Parti',
  ARRIVE: 'Arrivé',
  ANNULE: 'Annulé',
};
export const STATUT_VOL_BADGE = {
  PROGRAMME: 'badge-info',
  EMBARQUEMENT: 'badge-success',
  RETARDE: 'badge-warning',
  PARTI: 'badge-neutral',
  ARRIVE: 'badge-neutral',
  ANNULE: 'badge-danger',
};

export const STATUT_AVION = {
  EN_SERVICE: 'En service',
  EN_MAINTENANCE: 'En maintenance',
  RETIRE: 'Retiré',
};
export const STATUT_AVION_BADGE = {
  EN_SERVICE: 'badge-success',
  EN_MAINTENANCE: 'badge-warning',
  RETIRE: 'badge-neutral',
};

export const STATUT_RESSOURCE = {
  DISPONIBLE: 'Disponible',
  FERME: 'Fermé',
  EN_MAINTENANCE: 'En maintenance',
};
export const STATUT_RESSOURCE_BADGE = {
  DISPONIBLE: 'badge-success',
  FERME: 'badge-neutral',
  EN_MAINTENANCE: 'badge-warning',
};

export const TYPE_ACCES = { CONTACT: 'Au contact', AU_LARGE: 'Au large' };

export const TYPE_ENGIN = {
  TRACTEUR: 'Tracteur',
  PASSERELLE: 'Passerelle',
  CAMION_CARBURANT: 'Camion carburant',
  BUS_PISTE: 'Bus de piste',
  CHARGEUR: 'Chargeur',
};

export const FONCTION_EQUIPAGE = {
  COMMANDANT: 'Commandant de bord',
  COPILOTE: 'Copilote',
  CHEF_CABINE: 'Chef de cabine',
  PNC: 'Personnel navigant commercial',
};

export const TYPE_MOUVEMENT_PISTE = { DECOLLAGE: 'Décollage', ATTERRISSAGE: 'Atterrissage' };

export const STATUT_ESCALE = {
  PREVUE: 'Prévue',
  EN_COURS: 'En cours',
  TERMINEE: 'Terminée',
  ANNULEE: 'Annulée',
};
export const STATUT_ESCALE_BADGE = {
  PREVUE: 'badge-info',
  EN_COURS: 'badge-warning',
  TERMINEE: 'badge-success',
  ANNULEE: 'badge-neutral',
};

export const TYPE_CONTROLE = {
  SECURITE: 'Sécurité',
  CARBURANT: 'Carburant',
  TECHNIQUE: 'Technique',
  CABINE: 'Cabine',
};
export const RESULTAT_CONTROLE = { CONFORME: 'Conforme', NON_CONFORME: 'Non conforme' };
export const RESULTAT_CONTROLE_BADGE = { CONFORME: 'badge-success', NON_CONFORME: 'badge-danger' };

export const TYPE_TACHE = {
  NETTOYAGE: 'Nettoyage',
  AVITAILLEMENT: 'Avitaillement',
  CATERING: 'Catering',
  BAGAGES: 'Bagages',
  REPOUSSAGE: 'Repoussage',
  PASSERELLE: 'Passerelle',
};
export const STATUT_TACHE = {
  PLANIFIEE: 'Planifiée',
  EN_COURS: 'En cours',
  TERMINEE: 'Terminée',
  ANNULEE: 'Annulée',
};
export const STATUT_TACHE_BADGE = {
  PLANIFIEE: 'badge-info',
  EN_COURS: 'badge-warning',
  TERMINEE: 'badge-success',
  ANNULEE: 'badge-neutral',
};

export const TYPE_MOUVEMENT_VOL = {
  CREATION: 'Création',
  STATUT: 'Changement de statut',
  HORAIRE: 'Nouveaux horaires',
  AVION: "Changement d'avion",
};

/** Today's date as "2026-11-28" (local time, for the date filters). */
export function aujourdhui(): string {
  const now = new Date();
  const month = String(now.getMonth() + 1).padStart(2, '0');
  const day = String(now.getDate()).padStart(2, '0');
  return `${now.getFullYear()}-${month}-${day}`;
}
