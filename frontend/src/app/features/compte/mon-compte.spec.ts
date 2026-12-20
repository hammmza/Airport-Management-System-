import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { API_BASE_URL } from '../../core/config/api.config';
import { MonCompte } from './mon-compte';

/** Test values only: no real password. */
const ANCIEN = 'ancien-test-1';
const NOUVEAU = 'nouveau-test-1';

describe('Mon compte page', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      imports: [MonCompte],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  function type(page: HTMLElement, id: string, value: string): void {
    const input = page.querySelector<HTMLInputElement>(`#${id}`)!;
    input.value = value;
    input.dispatchEvent(new Event('input'));
  }

  function submit(page: HTMLElement): void {
    page.querySelector<HTMLFormElement>('form')!.dispatchEvent(new Event('submit'));
  }

  it('sends the old and the new password (never the confirmation)', () => {
    const fixture = TestBed.createComponent(MonCompte);
    fixture.detectChanges();
    const page = fixture.nativeElement as HTMLElement;

    type(page, 'ancienMotDePasse', ANCIEN);
    type(page, 'nouveauMotDePasse', NOUVEAU);
    type(page, 'confirmation', NOUVEAU);
    submit(page);

    const request = http.expectOne(`${API_BASE_URL}/auth/mon-compte/mot-de-passe`);
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual({ ancienMotDePasse: ANCIEN, nouveauMotDePasse: NOUVEAU });
    request.flush(null, { status: 204, statusText: 'No Content' });
  });

  it('does not send anything when the confirmation differs', () => {
    const fixture = TestBed.createComponent(MonCompte);
    fixture.detectChanges();
    const page = fixture.nativeElement as HTMLElement;

    type(page, 'ancienMotDePasse', ANCIEN);
    type(page, 'nouveauMotDePasse', NOUVEAU);
    type(page, 'confirmation', 'autre-valeur-1');
    submit(page);
    fixture.detectChanges();

    http.expectNone(`${API_BASE_URL}/auth/mon-compte/mot-de-passe`);
    expect(page.textContent).toContain('ne sont pas identiques');
  });

  it('shows the message of the backend when the old password is wrong', () => {
    const fixture = TestBed.createComponent(MonCompte);
    fixture.detectChanges();
    const page = fixture.nativeElement as HTMLElement;

    type(page, 'ancienMotDePasse', ANCIEN);
    type(page, 'nouveauMotDePasse', NOUVEAU);
    type(page, 'confirmation', NOUVEAU);
    submit(page);

    http
      .expectOne(`${API_BASE_URL}/auth/mon-compte/mot-de-passe`)
      .flush(
        { status: 409, message: "L'ancien mot de passe est incorrect." },
        { status: 409, statusText: 'Conflict' },
      );
    fixture.detectChanges();

    expect(page.querySelector('[role="alert"]')?.textContent).toContain(
      "L'ancien mot de passe est incorrect.",
    );
  });
});
