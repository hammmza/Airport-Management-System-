import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { API_BASE_URL } from '../config/api.config';
import { authInterceptor } from '../interceptors/auth.interceptor';
import { LoginResponse } from './auth.model';
import { AuthService, SESSION_KEY } from './auth.service';

/** A login answer that expires in one hour (or in the past with hoursLeft < 0). */
function loginResponse(hoursLeft = 1): LoginResponse {
  return {
    token: 'jeton-de-test',
    expireLe: new Date(Date.now() + hoursLeft * 3_600_000).toISOString(),
    utilisateur: {
      id: 3,
      email: 'operations@airport.tn',
      nom: 'Mansouri',
      prenom: 'Youssef',
      roles: ['AGENT_OPERATIONS'],
      permissions: ['VOLS_LIRE', 'VOLS_GERER'],
    },
  };
}

describe('AuthService and authInterceptor', () => {
  let http: HttpTestingController;

  function setup(): AuthService {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        provideRouter([]),
      ],
    });
    http = TestBed.inject(HttpTestingController);
    return TestBed.inject(AuthService);
  }

  beforeEach(() => localStorage.clear());
  afterEach(() => http.verify());

  it('saves the session after login and exposes the permissions', () => {
    const auth = setup();

    auth.login({ email: 'operations@airport.tn', motDePasse: 'x' }).subscribe();
    http.expectOne(`${API_BASE_URL}/auth/login`).flush(loginResponse());

    expect(auth.isLoggedIn()).toBe(true);
    expect(auth.user()?.prenom).toBe('Youssef');
    expect(auth.hasPermission('VOLS_GERER')).toBe(true);
    expect(auth.hasPermission('RH_GERER')).toBe(false);
    expect(localStorage.getItem(SESSION_KEY)).toContain('jeton-de-test');
  });

  it('restores a saved session but ignores an expired one', () => {
    localStorage.setItem(SESSION_KEY, JSON.stringify(loginResponse(-1)));
    expect(setup().isLoggedIn()).toBe(false);
    expect(localStorage.getItem(SESSION_KEY)).toBeNull();

    TestBed.resetTestingModule();
    localStorage.setItem(SESSION_KEY, JSON.stringify(loginResponse(1)));
    expect(setup().isLoggedIn()).toBe(true);
  });

  it('sends no Authorization header without login (passenger pages)', () => {
    setup();
    TestBed.inject(HttpClient).get(`${API_BASE_URL}/passagers`).subscribe();

    const request = http.expectOne(`${API_BASE_URL}/passagers`);
    expect(request.request.headers.has('Authorization')).toBe(false);
    request.flush([]);
  });

  it('sends the token to our API only, never to another site', () => {
    localStorage.setItem(SESSION_KEY, JSON.stringify(loginResponse()));
    setup();
    const client = TestBed.inject(HttpClient);

    client.get(`${API_BASE_URL}/vols`).subscribe();
    client.get('https://fonts.googleapis.com/css').subscribe();

    const api = http.expectOne(`${API_BASE_URL}/vols`);
    expect(api.request.headers.get('Authorization')).toBe('Bearer jeton-de-test');
    api.flush([]);
    const other = http.expectOne('https://fonts.googleapis.com/css');
    expect(other.request.headers.has('Authorization')).toBe(false);
    other.flush('');
  });

  it('clears the session when the API answers 401', () => {
    localStorage.setItem(SESSION_KEY, JSON.stringify(loginResponse()));
    const auth = setup();

    TestBed.inject(HttpClient)
      .get(`${API_BASE_URL}/auth/me`)
      .subscribe({ error: () => undefined });
    http
      .expectOne(`${API_BASE_URL}/auth/me`)
      .flush({ message: 'Connexion requise' }, { status: 401, statusText: 'Unauthorized' });

    expect(auth.isLoggedIn()).toBe(false);
    expect(localStorage.getItem(SESSION_KEY)).toBeNull();
  });
});
