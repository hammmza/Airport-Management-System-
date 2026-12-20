import { Routes } from '@angular/router';

import { crudRoute, tabsRoute } from '../../shared/crud/crud-routes';
import * as C from './stocks.config';

/**
 * Pages of the "Achats et stocks" module, under /stocks
 * (protected by permissionGuard + STOCKS_LIRE in app.routes.ts).
 */
export const STOCKS_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'etat' },
  tabsRoute('etat', 'Stocks', [
    ['stocks', C.STOCKS],
    ['alertes', C.ALERTES],
  ]),
  crudRoute('mouvements', C.MOUVEMENTS),
  tabsRoute('achats', 'Achats', [
    ['commandes', C.COMMANDES],
    ['lignes', C.LIGNES_COMMANDE],
    ['receptions', C.RECEPTIONS],
    ['lignes-reception', C.LIGNES_RECEPTION],
  ]),
  tabsRoute('referentiel', 'Référentiel', [
    ['articles', C.ARTICLES],
    ['entrepots', C.ENTREPOTS],
    ['fournisseurs', C.FOURNISSEURS],
  ]),
];
