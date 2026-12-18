import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { TranslatePipe } from '../../../core/i18n/t.pipe';
import { EspacePassager } from '../../passengers/models/espace.model';
import { PublicAirportService } from '../services/public-airport.service';

@Component({
  selector: 'app-public-my-booking',
  imports: [ReactiveFormsModule, DatePipe, TranslatePipe],
  template: `
    <section class="page-banner">
      <div class="dje-container">
        <span class="dje-eyebrow">Self-Service</span>
        <h1>{{ 'myBooking.title' | t }}</h1>
        <p>{{ 'myBooking.subtitle' | t }}</p>
      </div>
    </section>

    <section class="dje-section">
      <div class="dje-container lookup-shell">
        <form [formGroup]="form" class="lookup-form" (ngSubmit)="search()">
          <div class="field">
            <label for="mb-ref">{{ 'myBooking.reference' | t }}</label>
            <input id="mb-ref" type="text" formControlName="reference" placeholder="K7QZ2M" />
          </div>
          <div class="field">
            <label for="mb-email">{{ 'myBooking.email' | t }}</label>
            <input
              id="mb-email"
              type="email"
              formControlName="email"
              placeholder="voyageur@exemple.tn"
            />
          </div>
          <button type="submit" class="dje-btn-primary" [disabled]="form.invalid || loading()">
            {{ loading() ? 'Recherche…' : ('myBooking.search' | t) }}
          </button>
        </form>

        @if (errorMsg()) {
          <div class="error-box" role="alert">{{ errorMsg() }}</div>
        }

        @if (result(); as data) {
          <article class="trip-card">
            <div class="trip-head">
              <div>
                <span class="dje-eyebrow">Dossier {{ data.voyage.reservation.reference }}</span>
                <h2>{{ data.voyage.reservation.passagerNom }}</h2>
              </div>
              <span class="dje-status-pill on-time">{{ data.voyage.reservation.statut }}</span>
            </div>

            <dl class="trip-grid">
              <div>
                <dt>Vol</dt>
                <dd class="dje-mono">{{ data.voyage.reservation.numeroVol }}</dd>
              </div>
              <div>
                <dt>Départ</dt>
                <dd class="dje-mono">
                  {{ data.voyage.reservation.dateHeureDepart | date: 'dd/MM/yyyy · HH:mm' }}
                </dd>
              </div>
              <div>
                <dt>Classe</dt>
                <dd>{{ data.voyage.reservation.classe }}</dd>
              </div>
              @if (data.voyage.billet; as billet) {
                <div>
                  <dt>Billet (Démo)</dt>
                  <dd class="dje-mono">{{ billet.numeroBillet }}</dd>
                </div>
                <div>
                  <dt>Siège</dt>
                  <dd class="dje-mono">{{ billet.siegeNumero || 'Non attribué' }}</dd>
                </div>
                <div>
                  <dt>Enregistrement</dt>
                  <dd>{{ billet.dateEnregistrement ? 'Enregistré' : 'Non enregistré' }}</dd>
                </div>
              }
            </dl>
          </article>
        }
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
      .lookup-shell {
        max-width: 820px;
      }
      .lookup-form {
        display: grid;
        grid-template-columns: 1fr 1.4fr auto;
        gap: 12px;
        align-items: end;
        background: var(--dje-white);
        padding: 20px;
        border-radius: 10px;
        border: 1px solid var(--dje-border);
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
      .field input {
        height: 42px;
        padding: 0 12px;
        border: 1px solid var(--dje-border);
        border-radius: 6px;
        font-size: 14px;
      }
      .error-box {
        margin-top: 16px;
        padding: 14px 16px;
        border-radius: 8px;
        background: #fdecea;
        color: #a12016;
      }
      .trip-card {
        margin-top: 20px;
        background: var(--dje-white);
        border: 1px solid var(--dje-border);
        border-radius: 10px;
        padding: 24px;
      }
      .trip-head {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        gap: 12px;
        margin-bottom: 20px;
      }
      .trip-head h2 {
        margin: 4px 0 0;
        color: var(--dje-navy);
      }
      .trip-grid {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 16px;
        margin: 0;
      }
      .trip-grid dt {
        font-size: 12px;
        text-transform: uppercase;
        color: var(--dje-muted);
      }
      .trip-grid dd {
        margin: 4px 0 0;
        font-weight: 600;
        color: var(--dje-navy);
      }
      @media (max-width: 700px) {
        .lookup-form,
        .trip-grid {
          grid-template-columns: 1fr;
        }
      }
    `,
  ],
})
export class PublicMyBooking implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(PublicAirportService);
  private readonly route = inject(ActivatedRoute);

  protected readonly loading = signal(false);
  protected readonly errorMsg = signal<string | null>(null);
  protected readonly result = signal<EspacePassager | null>(null);

  protected readonly form = this.fb.nonNullable.group({
    reference: ['', [Validators.required, Validators.minLength(4)]],
    email: ['', [Validators.required, Validators.email]],
  });

  ngOnInit(): void {
    const ref = this.route.snapshot.queryParamMap.get('ref');
    if (ref) {
      this.form.patchValue({ reference: ref });
    }
  }

  protected search(): void {
    if (this.form.invalid || this.loading()) return;
    this.loading.set(true);
    this.errorMsg.set(null);
    this.result.set(null);

    const { reference, email } = this.form.getRawValue();
    this.api.findMyBooking(reference, email).subscribe({
      next: (data) => {
        this.result.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.errorMsg.set(
          'Aucune réservation trouvée pour cette référence et cette adresse email.',
        );
        this.loading.set(false);
      },
    });
  }
}
