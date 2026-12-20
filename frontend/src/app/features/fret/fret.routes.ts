import { Routes } from '@angular/router';

import { crudRoute } from '../../shared/crud/crud-routes';
import * as C from './fret.config';

/** Freight pages under /fret (permissionGuard + FRET_LIRE in app.routes.ts). */
export const FRET_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'expeditions' },
  crudRoute('expeditions', C.EXPEDITIONS),
  crudRoute('taches', C.TACHES_FRET),
  crudRoute('suivi', C.SUIVI_FRET),
];

/** /notifications: the notifications of the logged-in user. */
export const MES_NOTIFICATIONS_ROUTES: Routes = [crudRoute('', C.MES_NOTIFICATIONS)];

/** /annonces: public page, no login. */
export const ANNONCES_ROUTES: Routes = [crudRoute('', C.ANNONCES_PUBLIQUES)];

/** Announcements and notifications under /communication (COMMUNICATION_GERER). */
export const COMMUNICATION_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'annonces' },
  crudRoute('annonces', C.ANNONCES),
  crudRoute('notifications', C.NOTIFICATIONS),
];
