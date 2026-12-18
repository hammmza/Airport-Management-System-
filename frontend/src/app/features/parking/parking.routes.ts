import { Routes } from '@angular/router';

import { crudRoute, tabsRoute } from '../../shared/crud/crud-routes';
import * as C from './parking.config';

/**
 * Pages of the "Parking, transports et location" module, under /parking
 * (protected by permissionGuard + PARKING_LIRE in app.routes.ts).
 */
export const PARKING_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'entrees-sorties' },
  crudRoute('entrees-sorties', C.SESSIONS),
  crudRoute('reservations', C.RESERVATIONS_PARKING),
  tabsRoute('parkings', 'Parkings', [
    ['liste', C.PARKINGS],
    ['places', C.PLACES],
    ['tarifs', C.TARIFS],
  ]),
  tabsRoute('navettes', 'Navettes', [
    ['courses', C.COURSES],
    ['reservations', C.RESERVATIONS_NAVETTE],
    ['lignes', C.LIGNES],
    ['arrets-lignes', C.ARRETS_LIGNES],
    ['arrets', C.ARRETS],
  ]),
  crudRoute('demandes', C.DEMANDES),
  tabsRoute('transporteurs', 'Transporteurs', [
    ['vehicules', C.VEHICULES_TRANSPORT],
    ['conducteurs', C.CONDUCTEURS],
    ['prestataires', C.PRESTATAIRES],
  ]),
  tabsRoute('location', 'Location de véhicules', [
    ['reservations', C.LOCATIONS],
    ['vehicules', C.VEHICULES_LOCATION],
    ['clients', C.CLIENTS_LOCATION],
  ]),
];
