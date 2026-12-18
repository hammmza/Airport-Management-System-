import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';

import { API_BASE_URL } from '../../../core/config/api.config';
import { Login, safeReturnUrl } from './login';

describe('safeReturnUrl', () => {
  it('keeps an internal path', () => {
    expect(safeReturnUrl('/passengers/reservations')).toBe('/passengers/reservations');
  });

  it('refuses external addresses (open redirect)', () => {
    expect(safeReturnUrl('https://faux-site.example')).toBe('/staff');
    expect(safeReturnUrl('//faux-site.example')).toBe('/staff');
    expect(safeReturnUrl('/\\faux-site.example')).toBe('/staff');
    expect(safeReturnUrl(undefined)).toBe('/staff');
  });
});

describe('Login page', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      imports: [Login],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  function fill(page: HTMLElement, email: string, password: string): void {
    const emailInput = page.querySelector<HTMLInputElement>('#email')!;
    const passwordInput = page.querySelector<HTMLInputElement>('#motDePasse')!;
    emailInput.value = email;
    emailInput.dispatchEvent(new Event('input'));
    passwordInput.value = password;
    passwordInput.dispatchEvent(new Event('input'));
  }

  it('does not call the API when the form is invalid', async () => {
    const fixture = TestBed.createComponent(Login);
    fixture.detectChanges();
    const page = fixture.nativeElement as HTMLElement;

    page.querySelector<HTMLButtonElement>('button[type=submit]')!.click();
    await fixture.whenStable();
    fixture.detectChanges();

    expect(page.textContent).toContain('Saisissez un email valide');
    expect(page.textContent).toContain('Le mot de passe est obligatoire');
    http.expectNone(`${API_BASE_URL}/auth/login`);
  });

  it('shows the server message when the login is refused', async () => {
    const fixture = TestBed.createComponent(Login);
    fixture.detectChanges();
    const page = fixture.nativeElement as HTMLElement;

    fill(page, 'agent@airport.tn', 'mauvais');
    page.querySelector<HTMLButtonElement>('button[type=submit]')!.click();
    http
      .expectOne(`${API_BASE_URL}/auth/login`)
      .flush(
        { status: 401, message: 'Email ou mot de passe incorrect.' },
        { status: 401, statusText: 'Unauthorized' },
      );
    await fixture.whenStable();
    fixture.detectChanges();

    expect(page.querySelector('[role=alert]')?.textContent).toContain(
      'Email ou mot de passe incorrect.',
    );
    expect(page.querySelector<HTMLInputElement>('#motDePasse')!.value).toBe('');
  });

  it('goes back to the requested page after login', async () => {
    const router = TestBed.inject(Router);
    const navigate = vi.spyOn(router, 'navigateByUrl').mockResolvedValue(true);
    const fixture = TestBed.createComponent(Login);
    fixture.componentRef.setInput('retour', '/passengers/bagages');
    fixture.detectChanges();
    const page = fixture.nativeElement as HTMLElement;

    fill(page, 'agent@airport.tn', 'secret');
    page.querySelector<HTMLButtonElement>('button[type=submit]')!.click();
    http.expectOne(`${API_BASE_URL}/auth/login`).flush({
      token: 't',
      expireLe: new Date(Date.now() + 3_600_000).toISOString(),
      utilisateur: { id: 1, email: 'a', nom: 'N', prenom: 'P', roles: [], permissions: [] },
    });

    expect(navigate).toHaveBeenCalledWith('/passengers/bagages');
  });
});
