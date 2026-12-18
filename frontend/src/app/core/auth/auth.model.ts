/**
 * Mirrors the Java records of the auth module (com.airport.auth.dto).
 */

/** Body of POST /api/auth/login. */
export interface LoginRequest {
  email: string;
  motDePasse: string;
}

/** The logged-in user: identity, roles and permissions (VOLS_GERER, RH_LIRE...). */
export interface UtilisateurConnecte {
  id: number;
  email: string;
  nom: string;
  prenom: string;
  roles: string[];
  permissions: string[];
}

/** Answer of POST /api/auth/login. */
export interface LoginResponse {
  token: string;
  /** ISO date, for example "2026-11-27T18:00:00Z". */
  expireLe: string;
  utilisateur: UtilisateurConnecte;
}

/** Permission codes created in V104 and V105 (backend table permission_app). */
export type Permission =
  | 'UTILISATEURS_GERER'
  | 'JOURNAL_LIRE'
  | 'VOLS_LIRE'
  | 'VOLS_GERER'
  | 'RH_LIRE'
  | 'RH_GERER'
  | 'INCIDENTS_LIRE'
  | 'INCIDENTS_DECLARER'
  | 'INCIDENTS_GERER'
  | 'PASSAGERS_GERER'
  | 'PARKING_LIRE'
  | 'PARKING_GERER'
  | 'FACTURATION_LIRE'
  | 'FACTURATION_GERER'
  | 'STOCKS_LIRE'
  | 'STOCKS_GERER'
  | 'FRET_LIRE'
  | 'FRET_GERER'
  | 'COMMUNICATION_GERER'
  | 'MAINTENANCE_LIRE'
  | 'MAINTENANCE_GERER'
  | 'CMS_GERER'
  | 'PASSENGER_PORTAL';
