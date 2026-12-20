import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { SESSION_KEY } from '../../../core/auth/auth.service';
import { API_BASE_URL } from '../../../core/config/api.config';
import { ConfirmService } from '../../../core/services/confirm.service';
import { CrudConfig } from '../crud.model';
import { CrudPage } from './crud-page';

const CONFIG: CrudConfig = {
  title: 'Terminaux',
  endpoint: '/operations/terminaux',
  entityLabel: 'terminal',
  writePermission: 'VOLS_GERER',
  searchPlaceholder: 'Code ou nom',
  columns: [
    { key: 'code', label: 'Code', strong: true },
    { key: 'nom', label: 'Nom' },
    { key: 'statut', label: 'Statut', format: 'badge', labels: { OUVERT: 'Ouvert' } },
  ],
  fields: [
    { key: 'code', label: 'Code', type: 'text', required: true },
    { key: 'nom', label: 'Nom', type: 'text', required: true },
    { key: 'capacite', label: 'Capacité', type: 'number', min: 0 },
  ],
  actions: [
    {
      label: 'Fermer',
      path: (row) => `${row.id}/fermeture`,
      visible: (row) => row['statut'] === 'OUVERT',
      success: 'Terminal fermé',
    },
  ],
};

const ROWS = [
  { id: 1, code: 'T1', nom: 'Terminal 1', statut: 'OUVERT', capacite: 1000 },
  { id: 2, code: 'T2', nom: 'Terminal Été', statut: 'FERME', capacite: 500 },
];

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

describe('CrudPage', () => {
  let http: HttpTestingController;
  const url = `${API_BASE_URL}/operations/terminaux`;

  async function render() {
    TestBed.configureTestingModule({
      imports: [CrudPage],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(CrudPage);
    fixture.componentRef.setInput('config', CONFIG);
    fixture.detectChanges();
    http.expectOne(url).flush(ROWS);
    await fixture.whenStable();
    fixture.detectChanges();
    return { fixture, page: fixture.nativeElement as HTMLElement };
  }

  beforeEach(() => localStorage.clear());
  afterEach(() => http.verify());

  it('shows the rows with their formatted values', async () => {
    login(['VOLS_GERER']);
    const { page } = await render();

    const rows = page.querySelectorAll('tbody tr');
    expect(rows.length).toBe(2);
    expect(rows[0].textContent).toContain('T1');
    expect(rows[0].querySelector('.badge')?.textContent).toContain('Ouvert');
  });

  it('hides add, edit, delete and actions for a read-only user', async () => {
    login(['VOLS_LIRE']);
    const { page } = await render();

    expect(page.textContent).not.toContain('Ajouter');
    expect(page.querySelector('[aria-label^="Modifier"]')).toBeNull();
    expect(page.querySelector('[aria-label^="Supprimer"]')).toBeNull();
    expect(page.textContent).not.toContain('Fermer');
  });

  it('shows an action only on the rows where it applies', async () => {
    login(['VOLS_GERER']);
    const { page } = await render();

    const rows = page.querySelectorAll('tbody tr');
    expect(rows[0].textContent).toContain('Fermer');
    expect(rows[1].textContent).not.toContain('Fermer');
  });

  it('searches without accents or case', async () => {
    login(['VOLS_GERER']);
    const { fixture, page } = await render();

    const search = page.querySelector<HTMLInputElement>('#crud-search')!;
    search.value = 'ete';
    search.dispatchEvent(new Event('input'));
    fixture.detectChanges();

    const rows = page.querySelectorAll('tbody tr');
    expect(rows.length).toBe(1);
    expect(rows[0].textContent).toContain('T2');
  });

  it('validates then creates with numbers converted and blanks sent as null', async () => {
    login(['VOLS_GERER']);
    const { fixture, page } = await render();

    page.querySelector<HTMLButtonElement>('.page-actions .btn-primary')!.click();
    fixture.detectChanges();
    page.querySelector<HTMLButtonElement>('form button[type=submit]')!.click();
    fixture.detectChanges();
    expect(page.textContent).toContain('Ce champ est obligatoire.');
    http.expectNone({ method: 'POST', url });

    const set = (id: string, value: string) => {
      const input = page.querySelector<HTMLInputElement>(id)!;
      input.value = value;
      input.dispatchEvent(new Event('input'));
    };
    set('#f-code', ' T3 ');
    set('#f-nom', 'Terminal 3');
    set('#f-capacite', '1200');
    page.querySelector<HTMLButtonElement>('form button[type=submit]')!.click();

    const request = http.expectOne({ method: 'POST', url });
    expect(request.request.body).toEqual({ code: 'T3', nom: 'Terminal 3', capacite: 1200 });
    request.flush({ id: 3 });
    http.expectOne(url).flush(ROWS); // the list is reloaded
  });

  it('edits a multiple choice field as a list of ids', async () => {
    login(['VOLS_GERER']);
    TestBed.configureTestingModule({
      imports: [CrudPage],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(CrudPage);
    fixture.componentRef.setInput('config', {
      ...CONFIG,
      fields: [
        {
          key: 'roleIds',
          label: 'Rôles',
          type: 'multiselect',
          options: [
            { value: 1, label: 'Admin' },
            { value: 2, label: 'Agent' },
            { value: 3, label: 'RH' },
          ],
        },
      ],
    } satisfies CrudConfig);
    fixture.detectChanges();
    http.expectOne(url).flush([{ ...ROWS[0], roleIds: [2] }]);
    await fixture.whenStable();
    fixture.detectChanges();
    const page = fixture.nativeElement as HTMLElement;

    page.querySelector<HTMLButtonElement>('[aria-label="Modifier T1"]')!.click();
    fixture.detectChanges();
    await fixture.whenStable();
    const select = page.querySelector<HTMLSelectElement>('#f-roleIds')!;
    expect(select.multiple).toBe(true);
    expect([...select.selectedOptions].map((o) => o.textContent?.trim())).toEqual(['Agent']);

    select.options[2].selected = true;
    select.dispatchEvent(new Event('change'));
    page.querySelector<HTMLButtonElement>('form button[type=submit]')!.click();

    const request = http.expectOne({ method: 'PUT', url: `${url}/1` });
    expect(request.request.body).toEqual({ roleIds: [2, 3] });
    request.flush({ id: 1 });
    http.expectOne(url).flush(ROWS);
  });

  it('asks for confirmation before deleting', async () => {
    login(['VOLS_GERER']);
    const { page } = await render();
    const confirm = TestBed.inject(ConfirmService);

    page.querySelector<HTMLButtonElement>('[aria-label="Supprimer T1"]')!.click();
    expect(confirm.pending()?.confirmLabel).toBe('Supprimer');
    confirm.answer(true);
    await Promise.resolve();

    http.expectOne({ method: 'DELETE', url: `${url}/1` }).flush(null);
    http.expectOne(url).flush([ROWS[1]]);
  });

  it('shows an error state with a retry button when the API fails', async () => {
    login(['VOLS_GERER']);
    TestBed.configureTestingModule({
      imports: [CrudPage],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(CrudPage);
    fixture.componentRef.setInput('config', CONFIG);
    fixture.detectChanges();
    http.expectOne(url).flush(null, { status: 500, statusText: 'Error' });
    fixture.detectChanges();

    const page = fixture.nativeElement as HTMLElement;
    expect(page.textContent).toContain('Impossible de charger');
    expect(page.textContent).toContain('Réessayer');
  });
});
