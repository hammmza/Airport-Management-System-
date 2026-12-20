import { HttpClient, HttpContext, HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';

import { AuthService } from '../../core/auth/auth.service';
import { API_BASE_URL } from '../../core/config/api.config';
import { SKIP_ERROR_TOAST } from '../../core/interceptors/http-context';
import { ApiError } from '../../core/models/api-error.model';
import { ToastService } from '../../core/services/toast.service';
import { PageHeader } from '../../shared/components/page-header/page-header';

/** The two new passwords must be the same. */
function memesMotsDePasse(group: AbstractControl): ValidationErrors | null {
  const nouveau = group.get('nouveauMotDePasse')?.value;
  const confirmation = group.get('confirmation')?.value;
  return nouveau && confirmation && nouveau !== confirmation ? { differents: true } : null;
}

/**
 * "Mon compte" (/mon-compte): every logged-in user sees his account and changes his own
 * password. The old password is required (checked by the backend: PUT /api/auth/mon-compte/mot-de-passe).
 */
@Component({
  selector: 'app-mon-compte',
  imports: [ReactiveFormsModule, PageHeader],
  template: `
    <app-page-header
      title="Mon compte"
      subtitle="Vos informations de connexion et votre mot de passe."
    />

    @if (user(); as current) {
      <section class="card compte" aria-labelledby="identite-titre">
        <h2 id="identite-titre">Identité</h2>
        <dl>
          <dt>Nom</dt>
          <dd>{{ current.prenom }} {{ current.nom }}</dd>
          <dt>Email</dt>
          <dd>{{ current.email }}</dd>
          <dt>Rôles</dt>
          <dd>
            @if (superAdmin()) {
              <span class="badge badge-danger">Super administrateur</span>
            }
            {{ current.roles.join(', ') || '—' }}
          </dd>
        </dl>
      </section>
    }

    <section class="card compte" aria-labelledby="mdp-titre">
      <h2 id="mdp-titre">Changer mon mot de passe</h2>
      @if (superAdmin()) {
        <p class="muted">
          Super administrateur : au prochain redémarrage du backend, votre mot de passe redevient celui
          de la variable SUPERADMIN_PASSWORD. Mettez-la aussi à jour.
        </p>
      }
      @if (errorMessage(); as message) {
        <div class="alert alert-danger" role="alert">{{ message }}</div>
      }
      <form [formGroup]="form" (ngSubmit)="submit()" novalidate>
        <div class="form-field">
          <label for="ancienMotDePasse">Mot de passe actuel *</label>
          <input
            id="ancienMotDePasse"
            type="password"
            autocomplete="current-password"
            formControlName="ancienMotDePasse"
            [attr.aria-invalid]="showError('ancienMotDePasse')"
          />
          @if (showError('ancienMotDePasse')) {
            <span class="field-error">Saisissez votre mot de passe actuel.</span>
          }
        </div>
        <div class="form-field">
          <label for="nouveauMotDePasse">Nouveau mot de passe *</label>
          <input
            id="nouveauMotDePasse"
            type="password"
            autocomplete="new-password"
            formControlName="nouveauMotDePasse"
            [attr.aria-invalid]="showError('nouveauMotDePasse')"
          />
          @if (showError('nouveauMotDePasse')) {
            <span class="field-error">8 caractères minimum (100 maximum).</span>
          }
        </div>
        <div class="form-field">
          <label for="confirmation">Confirmer le nouveau mot de passe *</label>
          <input
            id="confirmation"
            type="password"
            autocomplete="new-password"
            formControlName="confirmation"
            [attr.aria-invalid]="showMismatch()"
          />
          @if (showMismatch()) {
            <span class="field-error">Les deux mots de passe ne sont pas identiques.</span>
          }
        </div>
        <button type="submit" class="btn btn-primary" [disabled]="submitting()">
          {{ submitting() ? 'Enregistrement…' : 'Changer le mot de passe' }}
        </button>
      </form>
    </section>
  `,
  styles: `
    .compte {
      max-width: 560px;
      margin-bottom: var(--space-4);
    }

    h2 {
      margin-top: 0;
      font-size: var(--text-lg);
    }

    dl {
      display: grid;
      grid-template-columns: max-content 1fr;
      gap: var(--space-2) var(--space-4);
      margin: 0;
    }

    dt {
      font-weight: 600;
    }

    dd {
      margin: 0;
      overflow-wrap: anywhere;
    }

    form {
      display: grid;
      gap: var(--space-3);
    }
  `,
})
export class MonCompte {
  private readonly fb = inject(FormBuilder);
  private readonly http = inject(HttpClient);
  private readonly auth = inject(AuthService);
  private readonly toast = inject(ToastService);

  protected readonly user = this.auth.user;
  protected readonly superAdmin = this.auth.isSuperAdmin;
  protected readonly submitting = signal(false);
  protected readonly errorMessage = signal<string | null>(null);

  protected readonly form = this.fb.nonNullable.group(
    {
      ancienMotDePasse: ['', [Validators.required, Validators.maxLength(100)]],
      nouveauMotDePasse: [
        '',
        [Validators.required, Validators.minLength(8), Validators.maxLength(100)],
      ],
      confirmation: ['', [Validators.required]],
    },
    { validators: memesMotsDePasse },
  );

  protected showError(field: keyof typeof this.form.controls): boolean {
    const control = this.form.controls[field];
    return control.invalid && (control.touched || control.dirty);
  }

  protected showMismatch(): boolean {
    const control = this.form.controls.confirmation;
    return (
      (control.touched || control.dirty) &&
      (control.invalid || this.form.hasError('differents'))
    );
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { ancienMotDePasse, nouveauMotDePasse } = this.form.getRawValue();
    this.submitting.set(true);
    this.errorMessage.set(null);
    // The error is shown in the page, under the title: no global toast.
    const context = new HttpContext().set(SKIP_ERROR_TOAST, true);
    this.http
      .put<void>(
        `${API_BASE_URL}/auth/mon-compte/mot-de-passe`,
        { ancienMotDePasse, nouveauMotDePasse },
        { context },
      )
      .subscribe({
        next: () => {
          this.submitting.set(false);
          this.form.reset();
          this.toast.success('Mot de passe modifié');
        },
        error: (error: HttpErrorResponse) => {
          this.submitting.set(false);
          this.form.controls.ancienMotDePasse.reset();
          const body = error.error as Partial<ApiError> | null;
          this.errorMessage.set(
            body?.fieldErrors?.['nouveauMotDePasse'] ??
              body?.message ??
              'Le mot de passe n’a pas pu être modifié. Réessayez.',
          );
        },
      });
  }
}
