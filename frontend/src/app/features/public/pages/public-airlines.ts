import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { TranslatePipe } from '../../../core/i18n/t.pipe';
import { PublicAirportService, PublicCompagnie } from '../services/public-airport.service';

@Component({
  selector: 'app-public-airlines',
  imports: [RouterLink, TranslatePipe],
  template: `
    <section class="page-banner">
      <div class="dje-container">
        <span class="dje-eyebrow">DJE Partners</span>
        <h1>{{ 'airlines.title' | t }}</h1>
        <p>{{ 'airlines.subtitle' | t }}</p>
      </div>
    </section>

    <section class="dje-section">
      <div class="dje-container">
        @if (loading()) {
          <p class="state-msg">{{ 'board.loading' | t }}</p>
        } @else if (error()) {
          <div class="state-msg">
            <p>{{ 'board.error' | t }}</p>
            <button type="button" class="dje-btn-secondary" (click)="load()">
              {{ 'board.retry' | t }}
            </button>
          </div>
        } @else if (airlines().length === 0) {
          <p class="state-msg">Aucune compagnie active enregistrée.</p>
        } @else {
          <div class="airlines-grid">
            @for (airline of airlines(); track airline.id) {
              <article class="airline-card">
                <div class="airline-head">
                  <span class="airline-iata dje-mono">{{ airline.codeIata }}</span>
                  @if (airline.codeOaci) {
                    <span class="airline-oaci dje-mono">ICAO: {{ airline.codeOaci }}</span>
                  }
                </div>
                <h2>{{ airline.nom }}</h2>
                <p class="airline-country">{{ airline.pays || 'International' }}</p>
                <a
                  [routerLink]="['/flights']"
                  [queryParams]="{ compagnie: airline.codeIata }"
                  class="dje-btn-secondary"
                >
                  {{ 'nav.flights' | t }} ({{ airline.codeIata }})
                </a>
              </article>
            }
          </div>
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
      .airlines-grid {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 18px;
      }
      .airline-card {
        background: var(--dje-white);
        border: 1px solid var(--dje-border);
        border-radius: 10px;
        padding: 22px;
        display: flex;
        flex-direction: column;
        gap: 10px;
      }
      .airline-head {
        display: flex;
        justify-content: space-between;
        align-items: center;
      }
      .airline-iata {
        display: inline-grid;
        place-items: center;
        padding: 6px 12px;
        border-radius: 6px;
        background: var(--dje-navy);
        color: #fff;
        font-weight: 700;
      }
      .airline-oaci {
        font-size: 12px;
        color: var(--dje-muted);
      }
      .airline-card h2 {
        margin: 4px 0 0;
        font-size: 19px;
        color: var(--dje-navy);
      }
      .airline-country {
        margin: 0 0 8px;
        color: var(--dje-muted);
        font-size: 14px;
      }
      .state-msg {
        text-align: center;
        padding: 36px;
        color: var(--dje-muted);
      }
      @media (max-width: 900px) {
        .airlines-grid {
          grid-template-columns: repeat(2, 1fr);
        }
      }
      @media (max-width: 600px) {
        .airlines-grid {
          grid-template-columns: 1fr;
        }
      }
    `,
  ],
})
export class PublicAirlines implements OnInit {
  private readonly api = inject(PublicAirportService);

  protected readonly airlines = signal<PublicCompagnie[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal(false);

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.loading.set(true);
    this.error.set(false);
    this.api.getAirlines(true).subscribe({
      next: (data) => {
        this.airlines.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.error.set(true);
        this.loading.set(false);
      },
    });
  }
}
