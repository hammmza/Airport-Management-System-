import { Route } from '@angular/router';

import { CrudConfig } from './crud.model';
import { TabLink } from './tabs-layout/tabs-layout';

/**
 * Helpers that write the routes of the CrudPage screens.
 * The components are lazy-loaded: their code is downloaded when the page opens.
 */

/** One CrudPage screen: { path, title, data: { config } }. */
export function crudRoute(path: string, config: CrudConfig): Route {
  return {
    path,
    title: `${config.title} - Airport`,
    loadComponent: () => import('./crud-page/crud-page').then((m) => m.CrudPage),
    data: { config },
  };
}

/**
 * Several CrudPage screens under one menu entry, with tabs.
 * The first tab opens by default.
 */
export function tabsRoute(path: string, label: string, tabs: [string, CrudConfig][]): Route {
  const links: TabLink[] = tabs.map(([tabPath, config]) => ({
    path: tabPath,
    label: config.title,
  }));
  return {
    path,
    loadComponent: () => import('./tabs-layout/tabs-layout').then((m) => m.TabsLayout),
    data: { tabs: links, label },
    children: [
      { path: '', pathMatch: 'full', redirectTo: tabs[0][0] },
      ...tabs.map(([tabPath, config]) => crudRoute(tabPath, config)),
    ],
  };
}
