import { Routes } from '@angular/router';

import { crudRoute, tabsRoute } from '../../shared/crud/crud-routes';
import * as C from './maintenance.config';

/** Maintenance pages under /maintenance (permissionGuard + MAINTENANCE_LIRE in app.routes.ts). */
export const MAINTENANCE_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'equipements' },
  tabsRoute('equipements', 'Équipements', [
    ['inventaire', C.EQUIPEMENTS],
    ['preventif', C.PLANS],
  ]),
  tabsRoute('ordres', 'Ordres de travail', [
    ['liste', C.ORDRES],
    ['interventions', C.INTERVENTIONS],
    ['pieces', C.PIECES],
  ]),
  tabsRoute('inspections', 'Inspections', [
    ['liste', C.INSPECTIONS],
    ['constats', C.CONSTATS],
    ['actions', C.ACTIONS_CORRECTIVES],
  ]),
  tabsRoute('exercices', 'Exercices d’urgence', [
    ['liste', C.EXERCICES],
    ['participants', C.PARTICIPANTS],
  ]),
];

/** Incident handling under /incidents (INCIDENTS_LIRE). */
export const INCIDENTS_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'liste' },
  crudRoute('liste', C.INCIDENTS),
  crudRoute('historique', C.HISTORIQUE_INCIDENTS),
  crudRoute('categories', C.CATEGORIES_INCIDENTS),
];

/** /signalement: any staff member allowed to declare an incident. */
export const SIGNALEMENT_ROUTES: Routes = [crudRoute('', C.MES_INCIDENTS)];
