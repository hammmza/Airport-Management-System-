import { HttpClient, HttpContext } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, map, tap } from 'rxjs';

import { API_BASE_URL } from '../config/api.config';
import { SKIP_ERROR_TOAST } from '../interceptors/http-context';
import { LoginRequest, LoginResponse, Permission, UtilisateurConnecte } from './auth.model';

/** localStorage key of the session (token + user). */
export const SESSION_KEY = 'ams_session';

/** What is kept in localStorage between two visits. */
interface StoredSession {
  token: string;
  expireLe: string;
  utilisateur: UtilisateurConnecte;
}

/**
 * Holds the logged-in user for the whole application.
 *
 * The token comes from POST /api/auth/login (Spring Security + JWT). It is kept in
 * localStorage so a page reload does not log the user out, until its expiry date.
 *
 * Permissions are used here only to show or hide buttons and menu entries:
 * the backend checks them again on every request, because the browser can be bypassed.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  private readonly session = signal<StoredSession | null>(readStoredSession());

  /** The logged-in user, or null. */
  readonly user = computed(() => this.session()?.utilisateur ?? null);
  readonly isLoggedIn = computed(() => this.session() !== null);
  /** The one super administrator (role SUPER_ADMIN): manages everything, including the ADMIN accounts. */
  readonly isSuperAdmin = computed(() => isSuperAdmin(this.user()));

  login(request: LoginRequest): Observable<UtilisateurConnecte> {
    // The login page shows its own error message under the form: no global toast.
    const context = new HttpContext().set(SKIP_ERROR_TOAST, true);
    return this.http.post<LoginResponse>(`${API_BASE_URL}/auth/login`, request, { context }).pipe(
      tap((response) => this.saveSession(response)),
      map((response) => response.utilisateur),
    );
  }

  /** Forgets the token (the server keeps nothing) and goes back to the login page. */
  logout(): void {
    this.clearSession();
    this.router.navigate(['/connexion']);
  }

  /** The token to send, or null if there is none or it has expired. */
  token(): string | null {
    const current = this.session();
    if (!current) {
      return null;
    }
    if (isExpired(current.expireLe)) {
      this.clearSession();
      return null;
    }
    return current.token;
  }

  hasPermission(permission: Permission): boolean {
    return this.user()?.permissions.includes(permission) ?? false;
  }

  /** Called when the API answers 401: the token is no longer valid. */
  clearSession(): void {
    this.session.set(null);
    try {
      localStorage.removeItem(SESSION_KEY);
    } catch {
      // localStorage can be blocked (private browsing): nothing to remove.
    }
  }

  private saveSession(response: LoginResponse): void {
    const stored: StoredSession = {
      token: response.token,
      expireLe: response.expireLe,
      utilisateur: response.utilisateur,
    };
    this.session.set(stored);
    try {
      localStorage.setItem(SESSION_KEY, JSON.stringify(stored));
    } catch {
      // Without localStorage the session simply lasts until the page is reloaded.
    }
  }
}

/** True for the super administrator (display only: the backend checks it again). */
export function isSuperAdmin(user: UtilisateurConnecte | null): boolean {
  return user?.roles.includes('SUPER_ADMIN') ?? false;
}

function isExpired(expireLe: string): boolean {
  const expiry = Date.parse(expireLe);
  return Number.isNaN(expiry) || expiry <= Date.now();
}

/** Reads the saved session; an expired or damaged one is ignored. */
function readStoredSession(): StoredSession | null {
  try {
    const raw = localStorage.getItem(SESSION_KEY);
    if (!raw) {
      return null;
    }
    const stored = JSON.parse(raw) as StoredSession;
    if (!stored.token || !stored.utilisateur || isExpired(stored.expireLe)) {
      localStorage.removeItem(SESSION_KEY);
      return null;
    }
    return stored;
  } catch {
    return null;
  }
}
