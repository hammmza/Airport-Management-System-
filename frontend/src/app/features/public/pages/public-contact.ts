import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { TranslatePipe } from '../../../core/i18n/t.pipe';
import { PublicAirportService, PublicContactResponse } from '../services/public-airport.service';

@Component({
  selector: 'app-public-contact',
  imports: [ReactiveFormsModule, TranslatePipe],
  template: `
    <section class="page-banner">
      <div class="dje-container">
        <span class="dje-eyebrow">DJE Support</span>
        <h1>{{ 'nav.contact' | t }}</h1>
        <p>Informations voyageurs, assistance PMR, bagages et suggestions.</p>
      </div>
    </section>

    <section class="dje-section">
      <div class="dje-container contact-grid">
        <div class="contact-info">
          <h2>Aéroport International de Djerba–Zarzis</h2>
          <p>4120 Mellita, Djerba, Tunisie (env. 9 km à l’ouest de Houmt Souk)</p>
          <dl>
            <div>
              <dt>Téléphone aéroport (OACA)</dt>
              <dd class="dje-mono">+216 75 650 233</dd>
            </div>
            <div>
              <dt>Fax aéroport</dt>
              <dd class="dje-mono">+216 75 650 585</dd>
            </div>
            <div>
              <dt>Statut de la plateforme</dt>
              <dd>Démonstration conceptuelle (non exploitée par l’OACA)</dd>
            </div>
          </dl>
        </div>

        <div class="contact-form-card">
          @if (confirmation()) {
            <div class="success-box">
              <h2>Demande enregistrée</h2>
              <p>{{ confirmation()!.message }}</p>
              <p class="dje-mono">Référence : {{ confirmation()!.reference }}</p>
              <button type="button" class="dje-btn-secondary" (click)="reset()">
                Nouveau message
              </button>
            </div>
          } @else {
            <form [formGroup]="form" (ngSubmit)="submit()">
              <div class="field">
                <label for="c-nom">Nom complet</label>
                <input id="c-nom" type="text" formControlName="nom" />
              </div>
              <div class="field">
                <label for="c-email">Email</label>
                <input id="c-email" type="email" formControlName="email" />
              </div>
              <div class="field">
                <label for="c-cat">Catégorie</label>
                <select id="c-cat" formControlName="categorie">
                  <option value="INFORMATION">Information générale</option>
                  <option value="ASSISTANCE">Assistance PMR</option>
                  <option value="BAGAGE">Bagage / Objet trouvé</option>
                  <option value="PARKING">Parking &amp; Transport</option>
                </select>
              </div>
              <div class="field">
                <label for="c-sujet">Sujet</label>
                <input id="c-sujet" type="text" formControlName="sujet" />
              </div>
              <div class="field">
                <label for="c-msg">Message</label>
                <textarea id="c-msg" rows="4" formControlName="message"></textarea>
              </div>
              @if (errorMsg()) {
                <p class="err-msg">{{ errorMsg() }}</p>
              }
              <button type="submit" class="dje-btn-primary" [disabled]="form.invalid || sending()">
                {{ sending() ? 'Envoi…' : 'Envoyer la demande' }}
              </button>
            </form>
          }
        </div>
      </div>
    </section>
  `,
  styles: [
    `
      .page-banner {
        background: var(--dje-navy);
        color: #fff;
        padding-block: 42px;
      }
      .page-banner h1 {
        margin: 8px 0;
        font-family: var(--dje-font-display);
        font-size: clamp(26px, 4vw, 38px);
      }
      .page-banner p {
        margin: 0;
        color: rgba(255, 255, 255, 0.8);
      }
      .contact-grid {
        display: grid;
        grid-template-columns: 1fr 1.3fr;
        gap: 28px;
      }
      .contact-info,
      .contact-form-card {
        background: var(--dje-white);
        border: 1px solid var(--dje-border);
        border-radius: 10px;
        padding: 24px;
      }
      .contact-info h2 {
        margin: 0 0 8px;
        color: var(--dje-navy);
      }
      .contact-info dl {
        display: grid;
        gap: 14px;
        margin: 20px 0 0;
      }
      .contact-info dt {
        font-size: 12px;
        text-transform: uppercase;
        color: var(--dje-muted);
      }
      .contact-info dd {
        margin: 3px 0 0;
        font-weight: 600;
        color: var(--dje-navy);
      }
      form {
        display: grid;
        gap: 14px;
      }
      .field {
        display: grid;
        gap: 6px;
      }
      .field label {
        font-size: 13px;
        font-weight: 600;
        color: var(--dje-navy);
      }
      .field input,
      .field select,
      .field textarea {
        padding: 10px 12px;
        border: 1px solid var(--dje-border);
        border-radius: 6px;
        font-size: 14px;
        font-family: inherit;
      }
      .err-msg {
        margin: 0;
        color: var(--danger);
        font-size: 13.5px;
      }
      .success-box {
        display: grid;
        gap: 12px;
      }
      .success-box h2 {
        margin: 0;
        color: var(--success);
      }
      @media (max-width: 768px) {
        .contact-grid {
          grid-template-columns: 1fr;
        }
      }
    `,
  ],
})
export class PublicContact {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(PublicAirportService);

  protected readonly sending = signal(false);
  protected readonly errorMsg = signal<string | null>(null);
  protected readonly confirmation = signal<PublicContactResponse | null>(null);

  protected readonly form = this.fb.nonNullable.group({
    nom: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
    categorie: ['INFORMATION'],
    sujet: ['', [Validators.required, Validators.maxLength(120)]],
    message: ['', [Validators.required, Validators.maxLength(2000)]],
  });

  protected submit(): void {
    if (this.form.invalid || this.sending()) return;
    this.sending.set(true);
    this.errorMsg.set(null);
    this.api.submitContact(this.form.getRawValue()).subscribe({
      next: (res) => {
        this.confirmation.set(res);
        this.sending.set(false);
      },
      error: () => {
        this.errorMsg.set('Impossible d’envoyer votre demande pour le moment.');
        this.sending.set(false);
      },
    });
  }

  protected reset(): void {
    this.confirmation.set(null);
    this.form.reset({ categorie: 'INFORMATION' });
  }
}
