import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, input, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';

import { AuthService } from '../../../core/auth/auth.service';
import { ApiError } from '../../../core/models/api-error.model';
import { ToastService } from '../../../core/services/toast.service';
import { Icon } from '../../../shared/components/icon/icon';

/**
 * Login page (/connexion). After a successful login, the user goes back to the
 * page they wanted (?retour=/operations/vols) or to the dashboard.
 */
@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule, Icon],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly toast = inject(ToastService);

  /** Query parameter ?retour=... (given as an input by withComponentInputBinding). */
  readonly retour = input<string>();

  protected readonly user = this.auth.user;
  protected readonly submitting = signal(false);
  protected readonly errorMessage = signal<string | null>(null);
  protected readonly showPassword = signal(false);

  protected readonly form = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
    motDePasse: ['', [Validators.required, Validators.maxLength(100)]],
  });

  protected showError(field: keyof typeof this.form.controls): boolean {
    const control = this.form.controls[field];
    return control.invalid && (control.touched || control.dirty);
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.submitting.set(true);
    this.errorMessage.set(null);

    this.auth.login(this.form.getRawValue()).subscribe({
      next: (utilisateur) => {
        this.toast.success(`Bienvenue, ${utilisateur.prenom} ${utilisateur.nom}`);
        const target = this.retour()
          ? safeReturnUrl(this.retour())
          : utilisateur.roles.includes('PASSENGER') && utilisateur.permissions.length <= 1
            ? '/passenger-portal'
            : '/staff';
        this.router.navigateByUrl(target);
      },
      error: (error: HttpErrorResponse) => {
        this.submitting.set(false);
        this.form.controls.motDePasse.reset();
        this.errorMessage.set(loginErrorMessage(error));
      },
    });
  }

  protected logout(): void {
    this.auth.logout();
  }
}

/**
 * Only an internal path is accepted ("/passengers"), never "https://other-site"
 * or "//other-site": otherwise a link could send the user to a fake site after login.
 */
export function safeReturnUrl(retour: string | undefined): string {
  if (retour && retour.startsWith('/') && !retour.startsWith('//') && !retour.includes('\\')) {
    return retour;
  }
  return '/staff';
}

function loginErrorMessage(error: HttpErrorResponse): string {
  if (error.status === 0) {
    return 'Impossible de joindre le serveur. Le backend Spring Boot est-il démarré ?';
  }
  const body = error.error as ApiError | null;
  return body?.message ?? 'La connexion a échoué. Réessayez.';
}
