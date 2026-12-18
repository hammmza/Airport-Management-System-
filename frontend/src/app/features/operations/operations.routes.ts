import { Routes } from '@angular/router';

import { crudRoute, tabsRoute } from '../../shared/crud/crud-routes';
import * as C from './operations.config';

/**
 * Pages of the "Vols et opérations" module, under /operations
 * (protected by permissionGuard + VOLS_LIRE in app.routes.ts).
 */
export const OPERATIONS_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'vols-du-jour' },
  crudRoute('vols-du-jour', C.VOLS_DU_JOUR),
  tabsRoute('flotte', 'Flotte', [
    ['compagnies', C.COMPAGNIES],
    ['modeles', C.MODELES],
    ['avions', C.AVIONS],
  ]),
  tabsRoute('vols', 'Vols', [
    ['liste', C.VOLS],
    ['historique', C.MOUVEMENTS],
  ]),
  tabsRoute('pistes', 'Pistes et créneaux', [
    ['creneaux', C.CRENEAUX],
    ['liste', C.PISTES],
  ]),
  tabsRoute('portes', 'Portes et stationnement', [
    ['affectations', C.AFFECTATIONS_PORTES],
    ['liste', C.PORTES],
    ['stationnement', C.STATIONNEMENTS],
    ['postes', C.POSTES],
  ]),
  tabsRoute('infrastructures', 'Infrastructures', [
    ['terminaux', C.TERMINAUX],
    ['comptoirs', C.AFFECTATIONS_COMPTOIRS],
    ['liste-comptoirs', C.COMPTOIRS],
    ['carrousels', C.AFFECTATIONS_CARROUSELS],
    ['liste-carrousels', C.CARROUSELS],
    ['hangars', C.AFFECTATIONS_HANGARS],
    ['liste-hangars', C.HANGARS],
  ]),
  tabsRoute('assistance-sol', 'Assistance au sol', [
    ['taches', C.TACHES_SOL],
    ['societes', C.SOCIETES_HANDLING],
    ['engins', C.ENGINS],
  ]),
  tabsRoute('equipages', 'Équipages', [
    ['affectations', C.EQUIPAGES],
    ['membres', C.MEMBRES_EQUIPAGE],
  ]),
  tabsRoute('escales', 'Escales', [
    ['liste', C.ESCALES],
    ['controles', C.CONTROLES_ESCALE],
  ]),
];
