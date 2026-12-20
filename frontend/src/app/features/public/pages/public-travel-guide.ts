import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

import { TranslatePipe } from '../../../core/i18n/t.pipe';

@Component({
  selector: 'app-public-travel-guide',
  imports: [RouterLink, TranslatePipe],
  template: `
    <section class="page-banner">
      <div class="dje-container">
        <span class="dje-eyebrow">{{ 'djerba.eyebrow' | t }}</span>
        <h1>{{ 'djerba.title' | t }}</h1>
        <p>{{ 'djerba.subtitle' | t }}</p>
      </div>
    </section>

    <section class="dje-section">
      <div class="dje-container guide-grid">
        <article class="guide-card">
          <img
            src="/images/verified/djerba-erriadh.jpg"
            alt="Architecture d’Erriadh et Djerbahood à Djerba"
          />
          <div class="guide-body">
            <h2>Erriadh, Djerbahood &amp; La Ghriba</h2>
            <p>
              Village traditionnel connu pour ses ruelles blanches, ses fresques d’art urbain et la
              synagogue historique de La Ghriba.
            </p>
          </div>
        </article>

        <article class="guide-card">
          <img
            src="/images/verified/djerba-guellala.jpg"
            alt="Poterie et patrimoine de Guellala à Djerba"
          />
          <div class="guide-body">
            <h2>Guellala &amp; Artisanat</h2>
            <p>
              Haut lieu de la poterie traditionnelle djerbienne et du musée du patrimoine
              insulaire au sud de l’île.
            </p>
          </div>
        </article>

        <article class="guide-card">
          <img
            src="/images/verified/djerba-sidi-yeti.jpg"
            alt="Littoral de Sidi Yeti à Djerba"
          />
          <div class="guide-body">
            <h2>Littoral de Sidi Yeti &amp; Felouques</h2>
            <p>
              Côte méditerranéenne, plages de sable fin et sorties maritimes traditionnelles depuis
              les ports de l’île.
            </p>
          </div>
        </article>
      </div>

      <div class="dje-container guide-cta">
        <a routerLink="/flights" class="dje-btn-primary">{{ 'hero.ctaSearch' | t }}</a>
        <a routerLink="/airport-access" class="dje-btn-secondary">{{ 'nav.access' | t }}</a>
        <a routerLink="/gallery" class="dje-btn-secondary">{{ 'nav.gallery' | t }}</a>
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
        max-width: 60ch;
      }
      .guide-grid {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 20px;
      }
      .guide-card {
        background: var(--dje-white);
        border: 1px solid var(--dje-border);
        border-radius: 10px;
        overflow: hidden;
      }
      .guide-card img {
        width: 100%;
        aspect-ratio: 16 / 10;
        object-fit: cover;
        display: block;
      }
      .guide-body {
        padding: 20px;
      }
      .guide-body h2 {
        margin: 0 0 8px;
        font-size: 18px;
        color: var(--dje-navy);
      }
      .guide-body p {
        margin: 0;
        color: var(--dje-muted);
        line-height: 1.6;
        font-size: 14px;
      }
      .guide-cta {
        display: flex;
        gap: 12px;
        flex-wrap: wrap;
        margin-top: 28px;
      }
      @media (max-width: 860px) {
        .guide-grid {
          grid-template-columns: 1fr;
        }
      }
    `,
  ],
})
export class PublicTravelGuide {}
