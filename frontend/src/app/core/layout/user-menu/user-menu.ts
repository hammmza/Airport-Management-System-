import { HttpClient, HttpContext } from '@angular/common/http';
import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterLink } from '@angular/router';
import { filter } from 'rxjs';

import { Icon } from '../../../shared/components/icon/icon';
import { AuthService } from '../../auth/auth.service';
import { API_BASE_URL } from '../../config/api.config';
import { SKIP_ERROR_TOAST } from '../../interceptors/http-context';

/**
 * Right side of the top bar: "Se connecter", or the notification bell, the user's name
 * and "Se déconnecter". A separate component keeps the layout files small.
 */
@Component({
  selector: 'app-user-menu',
  imports: [RouterLink, Icon],
  template: `
    @if (user(); as current) {
      <a
        class="btn btn-ghost btn-sm bell"
        routerLink="/notifications"
        [attr.aria-label]="
          nonLues() > 0 ? nonLues() + ' notification(s) non lue(s)' : 'Mes notifications'
        "
      >
        <app-icon name="bell" [size]="16" />
        @if (nonLues() > 0) {
          <span class="count" aria-hidden="true">{{ nonLues() }}</span>
        }
      </a>
      <a
        class="btn btn-ghost btn-sm user-name"
        routerLink="/mon-compte"
        [title]="current.email"
        [attr.aria-label]="current.prenom + ' ' + current.nom + ' : mon compte'"
      >
        <app-icon name="user-round" [size]="16" />
        <span class="label">{{ current.prenom }} {{ current.nom }}</span>
      </a>
      <button
        type="button"
        class="btn btn-ghost btn-sm"
        (click)="logout()"
        aria-label="Se déconnecter"
      >
        <app-icon name="log-out" [size]="16" />
        <span class="label">Déconnexion</span>
      </button>
    } @else {
      <a class="btn btn-secondary btn-sm" routerLink="/connexion" [queryParams]="returnParams()">
        <app-icon name="log-in" [size]="16" />
        <span>Se connecter</span>
      </a>
    }
  `,
  styles: `
    :host {
      display: inline-flex;
      align-items: center;
      gap: var(--space-2);
    }

    .user-name {
      display: inline-flex;
      align-items: center;
      gap: 6px;
      font-size: var(--text-sm);
      font-weight: 500;
      white-space: nowrap;
    }

    .bell {
      position: relative;
    }

    .count {
      position: absolute;
      top: 0;
      right: 0;
      min-width: 16px;
      padding: 0 4px;
      border-radius: 999px;
      background: var(--danger);
      color: #fff;
      font-size: 10px;
      line-height: 16px;
      text-align: center;
    }

    @media (max-width: 560px) {
      .label {
        display: none;
      }
    }
  `,
})
export class UserMenu implements OnInit {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly http = inject(HttpClient);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly user = this.auth.user;
  /** Unread notifications of the logged-in user (0 when logged out or unknown). */
  protected readonly nonLues = signal(0);

  ngOnInit(): void {
    this.rafraichir();
    // Re-count after every navigation (for example after reading a notification).
    this.router.events
      .pipe(
        filter((event) => event instanceof NavigationEnd),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe(() => this.rafraichir());
  }

  /**
   * After login, come back to the current page (except from the login page itself).
   * A plain method, not a computed(): router.url is not a signal, so it is read
   * again at each change detection (after every navigation).
   */
  protected returnParams(): Record<string, string> {
    const url = this.router.url;
    return url.startsWith('/connexion') || url === '/' ? {} : { retour: url };
  }

  protected logout(): void {
    this.nonLues.set(0);
    this.auth.logout();
  }

  private rafraichir(): void {
    if (!this.auth.isLoggedIn()) {
      this.nonLues.set(0);
      return;
    }
    // A failure (backend stopped...) must not show an error toast on every page change.
    const context = new HttpContext().set(SKIP_ERROR_TOAST, true);
    this.http
      .get<{ nombre: number }>(`${API_BASE_URL}/communication/mes-notifications/non-lues`, {
        context,
      })
      .subscribe({
        next: (reponse) => this.nonLues.set(reponse.nombre),
        error: () => this.nonLues.set(0),
      });
  }
}
