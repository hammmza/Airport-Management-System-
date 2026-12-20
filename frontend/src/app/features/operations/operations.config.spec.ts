import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { SESSION_KEY } from '../../core/auth/auth.service';
import { API_BASE_URL } from '../../core/config/api.config';
import { CrudPage } from '../../shared/crud/crud-page/crud-page';
import { CrudConfig } from '../../shared/crud/crud.model';
import * as C from './operations.config';
import { OPERATIONS_ROUTES } from './operations.routes';
import { aujourdhui } from './operations.labels';

describe('Operations screens', () => {
  const configs = Object.entries(C).filter(([, value]) => typeof value === 'object') as [
    string,
    CrudConfig,
  ][];

  it('every screen calls the operations API and has unique field keys', () => {
    expect(configs.length).toBeGreaterThan(15);
    for (const [name, config] of configs) {
      expect(config.endpoint, name).toMatch(/^\/operations\//);
      const keys = config.fields.map((field) => field.key);
      expect(new Set(keys).size, name).toBe(keys.length);
    }
  });

  it('every menu entry of the module has a route', () => {
    const paths = OPERATIONS_ROUTES.map((route) => route.path);
    for (const path of ['vols-du-jour', 'vols', 'flotte', 'pistes', 'portes', 'escales']) {
      expect(paths).toContain(path);
    }
  });

  it("'Vols du jour' loads today's flights and the indicators", () => {
    localStorage.setItem(
      SESSION_KEY,
      JSON.stringify({
        token: 't',
        expireLe: new Date(Date.now() + 3_600_000).toISOString(),
        utilisateur: {
          id: 1,
          email: 'a',
          nom: 'N',
          prenom: 'P',
          roles: [],
          permissions: ['VOLS_LIRE'],
        },
      }),
    );
    TestBed.configureTestingModule({
      imports: [CrudPage],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    const http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(CrudPage);
    fixture.componentRef.setInput('config', C.VOLS_DU_JOUR);
    fixture.detectChanges();

    http.expectOne(`${API_BASE_URL}/operations/vols?date=${aujourdhui()}`).flush([]);
    http
      .expectOne(`${API_BASE_URL}/operations/tableau-de-bord`)
      .flush([{ libelle: 'Vols du jour', valeur: '4', detail: null, ton: 'info' }]);
    fixture.detectChanges();

    const page = fixture.nativeElement as HTMLElement;
    expect(page.querySelector('app-indicateurs')?.textContent).toContain('Vols du jour');
    // Read-only user: no status action, no add button.
    expect(page.textContent).not.toContain('Ajouter');
    http.verify();
    localStorage.clear();
  });
});
