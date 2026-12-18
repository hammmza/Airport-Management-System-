import { Routes } from '@angular/router';

import { crudRoute, tabsRoute } from '../../shared/crud/crud-routes';
import * as C from './rh.config';

/** Human resources pages under /rh (permissionGuard + RH_LIRE in app.routes.ts). */
export const RH_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'personnel' },
  tabsRoute('personnel', 'Personnel', [
    ['employes', C.EMPLOYES],
    ['contrats', C.CONTRATS],
    ['departements', C.DEPARTEMENTS],
    ['postes', C.POSTES],
  ]),
  tabsRoute('formations', 'Compétences et formations', [
    ['habilitations', C.COMPETENCES_EMPLOYES],
    ['catalogue', C.FORMATIONS],
    ['inscriptions', C.INSCRIPTIONS],
    ['referentiel', C.COMPETENCES],
  ]),
  tabsRoute('plannings', 'Plannings', [
    ['liste', C.PLANNINGS],
    ['affectations', C.AFFECTATIONS],
  ]),
  crudRoute('pointages', C.POINTAGES),
  tabsRoute('conges', 'Congés', [
    ['demandes', C.CONGES],
    ['decisions', C.DECISIONS_CONGES],
  ]),
  tabsRoute('acces', 'Badges et accès', [
    ['lecteur', C.CONTROLE_ACCES],
    ['badges', C.BADGES],
    ['autorisations', C.AUTORISATIONS],
    ['zones', C.ZONES],
  ]),
];

/** Accounts and roles under /admin (UTILISATEURS_GERER). */
export const ADMIN_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'utilisateurs' },
  crudRoute('utilisateurs', C.UTILISATEURS),
  crudRoute('roles', C.ROLES),
];

/** Logs under /journal (JOURNAL_LIRE, read only). */
export const JOURNAL_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'actions' },
  crudRoute('actions', C.JOURNAL_ACTIONS),
  crudRoute('acces', C.JOURNAL_ACCES),
];
