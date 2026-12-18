import { Routes } from '@angular/router';

import { crudRoute, tabsRoute } from '../../shared/crud/crud-routes';
import * as C from './facturation.config';

/**
 * Pages of the "Facturation et gestion commerciale" module, under /facturation
 * (protected by permissionGuard + FACTURATION_LIRE in app.routes.ts).
 */
export const FACTURATION_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'factures' },
  tabsRoute('factures', 'Factures', [
    ['liste', C.FACTURES],
    ['lignes', C.LIGNES_FACTURE],
    ['reglements', C.REGLEMENTS],
    ['avoirs', C.AVOIRS],
  ]),
  crudRoute('prestations', C.PRESTATIONS),
  tabsRoute('commercial', 'Gestion commerciale', [
    ['clients', C.CLIENTS],
    ['contrats', C.CONTRATS],
    ['baux', C.BAUX],
    ['locaux', C.LOCAUX],
    ['ventes', C.RAPPORTS_VENTES],
  ]),
  crudRoute('baremes', C.BAREMES),
  tabsRoute('budgets', 'Budgets', [
    ['liste', C.BUDGETS],
    ['lignes', C.LIGNES_BUDGET],
    ['depenses', C.DEPENSES],
  ]),
];
