import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

import { TranslatePipe } from '../../../core/i18n/t.pipe';

@Component({
  selector: 'app-public-access',
  imports: [RouterLink, TranslatePipe],
  template: `
    <section class="page-banner">
      <div class="dje-container">
        <span class="dje-eyebrow">Mellita · 4120 Djerba</span>
        <h1>{{ 'nav.access' | t }}</h1>
        <p>
          Situé à Mellita, à environ 9 km à l’ouest de Houmt Souk, l’aéroport dessert l’île de
          Djerba et le sud-est tunisien (Zarzis).
        </p>
      </div>
    </section>

    <section class="dje-section">
      <div class="dje-container access-layout">
        <div class="access-media">
          <img
            src="/images/verified/djerba-island-nasa.jpg"
            alt="Vue satellitaire de l’île de Djerba (NASA)"
          />
          <p class="caption">Vue satellitaire NASA de l’île de Djerba et du littoral du golfe de Gabès.</p>
        </div>

        <div class="access-cards">
          <article class="info-card">
            <h2>Taxis officiels</h2>
            <p>
              Stationnement directement face au hall des Arrivées (taxis individuels jaunes et
              grands taxis collectifs). Un tarif majoré de nuit s’applique généralement après 21h00.
            </p>
          </article>
          <article class="info-card">
            <h2>Location de véhicules &amp; Navettes</h2>
            <p>
              Plusieurs agences de location disposent de comptoirs dans le hall Arrivées. Les
              navettes hôtelières et transferts privés accueillent les voyageurs à la sortie du
              terminal.
            </p>
          </article>
          <article class="info-card">
            <h2>Parking aérogare</h2>
            <p>
              Un parking de surface pour véhicules légers et bus est aménagé face à l’aérogare. Les
              tarifs horaires/journaliers sont affichés à l’entrée du parc.
            </p>
            <a routerLink="/services/parking" class="dje-btn-secondary">Détails parking</a>
          </article>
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
        max-width: 62ch;
      }
      .access-layout {
        display: grid;
        grid-template-columns: 1fr 1.2fr;
        gap: 28px;
        align-items: start;
      }
      .access-media {
        background: var(--dje-white);
        border: 1px solid var(--dje-border);
        border-radius: 10px;
        overflow: hidden;
      }
      .access-media img {
        width: 100%;
        display: block;
      }
      .caption {
        margin: 0;
        padding: 12px 16px;
        font-size: 13px;
        color: var(--dje-muted);
      }
      .access-cards {
        display: grid;
        gap: 16px;
      }
      .info-card {
        background: var(--dje-white);
        border: 1px solid var(--dje-border);
        border-radius: 10px;
        padding: 22px;
      }
      .info-card h2 {
        margin: 0 0 8px;
        font-size: 18px;
        color: var(--dje-navy);
      }
      .info-card p {
        margin: 0 0 12px;
        color: var(--dje-muted);
        line-height: 1.6;
      }
      @media (max-width: 820px) {
        .access-layout {
          grid-template-columns: 1fr;
        }
      }
    `,
  ],
})
export class PublicAccess {}
