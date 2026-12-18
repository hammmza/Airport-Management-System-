import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { I18nService } from '../../../core/i18n/i18n.service';
import { TranslatePipe } from '../../../core/i18n/t.pipe';
import { CmsFaqItem, PublicAirportService } from '../services/public-airport.service';

@Component({
  selector: 'app-public-info',
  imports: [RouterLink, TranslatePipe],
  template: `
    <section class="page-banner">
      <div class="dje-container">
        <span class="dje-eyebrow">DJE / DTTJ</span>
        <h1>{{ 'useful.title' | t }}</h1>
        <p>Données vérifiées sur l’Aéroport International de Djerba–Zarzis et foire aux questions.</p>
      </div>
    </section>

    <section class="dje-section">
      <div class="dje-container info-grid">
        <div class="facts-card">
          <h2>Fiche d’identité de l’aéroport</h2>
          <dl>
            <div>
              <dt>Nom officiel</dt>
              <dd>Aéroport International de Djerba–Zarzis</dd>
            </div>
            <div>
              <dt>Codes IATA / ICAO</dt>
              <dd class="dje-mono">DJE / DTTJ</dd>
            </div>
            <div>
              <dt>Localisation</dt>
              <dd>4120 Mellita, Djerba (env. 9 km à l’ouest de Houmt Souk)</dd>
            </div>
            <div>
              <dt>Téléphone / Fax</dt>
              <dd class="dje-mono">+216 75 650 233 / +216 75 650 585</dd>
            </div>
            <div>
              <dt>Services vérifiés au terminal</dt>
              <dd>
                Terminal unique multi-niveaux, bureaux de change &amp; DAB, Duty Free, cafés,
                location de voitures, infirmerie, bureau ONTT, salon VIP et parking face au terminal.
              </dd>
            </div>
            <div>
              <dt>Statut de cette plateforme</dt>
              <dd>
                Concept de démonstration : les horaires de vols et réservations utilisent des données
                synthétiques (<span class="dje-mono">DEMO DATA</span>).
              </dd>
            </div>
          </dl>
          <a routerLink="/contact" class="dje-btn-primary">{{ 'nav.contact' | t }}</a>
        </div>

        <div class="faq-card">
          <h2>{{ 'faq.title' | t }}</h2>
          <div class="faq-list">
            @for (faq of faqs(); track faq.id) {
              <details class="faq-item">
                <summary>{{ faq.question }}</summary>
                <p>{{ faq.answer }}</p>
              </details>
            }
          </div>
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
      .info-grid {
        display: grid;
        grid-template-columns: 1fr 1.2fr;
        gap: 24px;
      }
      .facts-card,
      .faq-card {
        background: var(--dje-white);
        border: 1px solid var(--dje-border);
        border-radius: 10px;
        padding: 24px;
      }
      .facts-card h2,
      .faq-card h2 {
        margin: 0 0 18px;
        color: var(--dje-navy);
        font-size: 20px;
      }
      .facts-card dl {
        margin: 0 0 20px;
        display: grid;
        gap: 14px;
      }
      .facts-card dt {
        font-size: 12px;
        text-transform: uppercase;
        color: var(--dje-muted);
      }
      .facts-card dd {
        margin: 4px 0 0;
        color: var(--dje-ink);
        line-height: 1.5;
      }
      .faq-list {
        display: grid;
        gap: 10px;
      }
      .faq-item {
        border: 1px solid var(--dje-border);
        border-radius: 8px;
        padding: 12px 14px;
        background: var(--dje-ivory);
      }
      .faq-item summary {
        font-weight: 600;
        color: var(--dje-navy);
        cursor: pointer;
      }
      .faq-item p {
        margin: 10px 0 0;
        color: var(--dje-muted);
        line-height: 1.6;
        font-size: 14px;
      }
      @media (max-width: 820px) {
        .info-grid {
          grid-template-columns: 1fr;
        }
      }
    `,
  ],
})
export class PublicInfo implements OnInit {
  private readonly api = inject(PublicAirportService);
  private readonly i18n = inject(I18nService);

  protected readonly faqs = signal<CmsFaqItem[]>([
    {
      id: 1,
      category: 'ACCESS',
      locale: 'fr',
      question: 'Où se situe l’aéroport de Djerba–Zarzis ?',
      answer:
        'L’aéroport est situé à Mellita (4120), à environ 9 km à l’ouest de Houmt Souk sur l’île de Djerba.',
      sortOrder: 1,
    },
    {
      id: 2,
      category: 'TRANSPORT',
      locale: 'fr',
      question: 'Quels moyens de transport sont disponibles à l’arrivée ?',
      answer:
        'Des taxis officiels stationnent devant le hall Arrivées. Des comptoirs de location de voitures et des navettes hôtelières sont également présents au terminal.',
      sortOrder: 2,
    },
    {
      id: 3,
      category: 'BOOKING',
      locale: 'fr',
      question: 'Les réservations sur cette plateforme sont-elles réelles ?',
      answer:
        'Non. Il s’agit d’une démonstration utilisant des données synthétiques et un paiement simulé.',
      sortOrder: 3,
    },
  ]);

  ngOnInit(): void {
    this.api.getCmsFaqs(this.i18n.lang(), true).subscribe({
      next: (data) => {
        if (data.length > 0) {
          this.faqs.set(data);
        }
      },
      error: () => {
        // Keep verified static fallback
      },
    });
  }
}
