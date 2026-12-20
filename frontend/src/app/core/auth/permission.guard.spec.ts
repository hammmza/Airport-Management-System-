import { provideHttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import {
  ActivatedRouteSnapshot,
  Router,
  RouterStateSnapshot,
  UrlTree,
  provideRouter,
} from '@angular/router';

import { visibleNavigation } from '../layout/navigation';
import { SESSION_KEY } from './auth.service';
import { permissionGuard } from './permission.guard';

function login(permissions: string[]): void {
  localStorage.setItem(
    SESSION_KEY,
    JSON.stringify({
      token: 't',
      expireLe: new Date(Date.now() + 3_600_000).toISOString(),
      utilisateur: { id: 1, email: 'a', nom: 'N', prenom: 'P', roles: [], permissions },
    }),
  );
}

describe('permissionGuard', () => {
  function run(permission: string): boolean | UrlTree {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideRouter([])] });
    const route = { data: { permission } } as unknown as ActivatedRouteSnapshot;
    const state = { url: '/operations/vols' } as RouterStateSnapshot;
    return TestBed.runInInjectionContext(() => permissionGuard(route, state)) as boolean | UrlTree;
  }

  beforeEach(() => localStorage.clear());

  it('sends a visitor to the login page, then back to the page', () => {
    const result = run('VOLS_LIRE') as UrlTree;
    const router = TestBed.inject(Router);
    expect(router.serializeUrl(result)).toBe('/connexion?retour=%2Foperations%2Fvols');
  });

  it('refuses a user without the permission', () => {
    login(['RH_LIRE']);
    const result = run('VOLS_LIRE') as UrlTree;
    expect(TestBed.inject(Router).serializeUrl(result)).toBe('/staff');
  });

  it('lets a user with the permission in', () => {
    login(['VOLS_LIRE']);
    expect(run('VOLS_LIRE')).toBe(true);
  });
});

describe('visibleNavigation', () => {
  const sections = [
    { title: '', items: [{ label: 'Accueil', route: '/', icon: 'plane' as const }] },
    {
      title: 'Opérations',
      items: [
        {
          label: 'Vols',
          route: '/operations',
          icon: 'plane' as const,
          permission: 'VOLS_LIRE' as const,
        },
      ],
    },
  ];

  it('hides the entries and the empty sections the user may not open', () => {
    expect(visibleNavigation(sections, () => false).map((s) => s.title)).toEqual(['']);
    expect(visibleNavigation(sections, () => true).length).toBe(2);
  });
});
