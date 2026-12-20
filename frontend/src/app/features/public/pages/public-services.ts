import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';

import { TranslatePipe } from '../../../core/i18n/t.pipe';
import { Icon } from '../../../shared/components/icon/icon';

type ServiceTopic =
  | 'overview'
  | 'parking'
  | 'transport'
  | 'baggage'
  | 'assistance'
  | 'shops'
  | 'restaurants';

@Component({
  selector: 'app-public-services',
  imports: [RouterLink, Icon, TranslatePipe],
  template: `
    <section class="page-banner">
      <div class="dje-container">
        <span class="dje-eyebrow">{{ 'services.eyebrow' | t }}</span>
        <h1>{{ 'services.title' | t }}</h1>
        <p>{{ 'services.subtitle' | t }}</p>
      </div>
    </section>

    <section class="dje-section">
      <div class="dje-container">
        <nav class="subnav" aria-label="Services">
          <a routerLink="/services" [class.active]="topic() === 'overview'">Vue d’ensemble</a>
          <a routerLink="/services/parking" [class.active]="topic() === 'parking'">
            {{ 'services.parking' | t }}
          </a>
          <a routerLink="/services/transport" [class.active]="topic() === 'transport'">
            {{ 'services.transport' | t }}
          </a>
          <a routerLink="/services/baggage" [class.active]="topic() === 'baggage'">
            {{ 'services.baggage' | t }}
          </a>
          <a routerLink="/services/assistance" [class.active]="topic() === 'assistance'">
            {{ 'services.assistance' | t }}
          </a>
          <a routerLink="/services/shops" [class.active]="topic() === 'shops'">
            Boutiques &amp; Duty Free
          </a>
          <a routerLink="/services/restaurants" [class.active]="topic() === 'restaurants'">
            Cafés &amp; Restauration
          </a>
        </nav>

        @switch (topic()) {
          @case ('parking') {
            <div class="service-detail-grid">
              <article class="info-card">
                <h2>Stationnement P1 — Courte durée &amp; Dépose-minute</h2>
                <p>
                  Situé immédiatement face au hall des départs et des arrivées. Les 15 premières
                  minutes sont gratuites pour le dépose-minute.
                </p>
                <ul>
                  <li>Accès direct piéton vers le Terminal 1</li>
                  <li>Places réservées PMR à proximité immédiate des portes</li>
                  <li>Ouvert 24h/24 et 7j/7</li>
                </ul>
              </article>
              <article class="info-card">
                <h2>Stationnement P2 — Longue durée</h2>
                <p>
                  Idéal pour les séjours de 2 jours et plus avec tarification plafonnée à la
                  journée.
                </p>
                <ul>
                  <li>Zone éclairée et surveillée en continu</li>
                  <li>Distance à pied : 3 minutes de l’aérogare</li>
                </ul>
                <a routerLink="/contact" class="dje-btn-secondary">Demander une information</a>
              </article>
            </div>
          }
          @case ('transport') {
            <div class="service-detail-grid">
              <article class="info-card">
                <h2>Taxis officiels &amp; Transferts</h2>
                <p>
                  Stationnement des taxis agréés à la sortie du hall Arrivées. Compteur officiel
                  réglementé vers Houmt Souk (15 min), Midoun / Zone Touristique (25 min) et Zarzis
                  (45 min).
                </p>
              </article>
              <article class="info-card">
                <h2>Navettes hôtelières &amp; Location de véhicules</h2>
                <p>
                  Les comptoirs des agences de location de voitures et les points de rencontre des
                  navettes touristiques se trouvent dans le hall Arrivées.
                </p>
                <a routerLink="/travel-guide" class="dje-btn-secondary">
                  {{ 'djerba.cta' | t }}
                </a>
              </article>
            </div>
          }
          @case ('baggage') {
            <div class="service-detail-grid">
              <article class="info-card">
                <h2>Franchises &amp; Enregistrement</h2>
                <p>
                  Conformément aux standards de l’aéroport, les bagages en soute sont généralement
                  limités à 32 kg par pièce et les bagages cabine à 10 kg selon la compagnie.
                </p>
                <ul>
                  <li>Service d’emballage protecteur dans le hall Départs</li>
                  <li>Chariots à bagages disponibles gratuitement</li>
                  <li>Carrousels d’arrivée situés au niveau rez-de-chaussée</li>
                </ul>
              </article>
              <article class="info-card">
                <h2>Bagage retardé ou objet trouvé</h2>
                <p>
                  En cas d’incident bagage ou d’objet oublié dans le terminal, contactez notre
                  bureau des services passagers avec votre référence de vol.
                </p>
                <a routerLink="/contact" class="dje-btn-primary">Contacter le service bagages</a>
              </article>
            </div>
          }
          @case ('assistance') {
            <div class="service-detail-grid">
              <article class="info-card">
                <h2>Assistance Passagers à Mobilité Réduite (PMR)</h2>
                <p>
                  Un accompagnement dédié gratuit est assuré de l’arrivée à l’aérogare jusqu’à
                  l’embarquement à bord. Merci de signaler votre besoin au moins 48 heures avant le
                  départ.
                </p>
                <a routerLink="/contact" class="dje-btn-primary">Demander une assistance</a>
              </article>
              <article class="info-card">
                <h2>Familles &amp; Accessibilité</h2>
                <p>
                  Espaces nurserie, ascenseurs accessibles, cheminements sans marche et files
                  prioritaires aux contrôles de sûreté.
                </p>
              </article>
            </div>
          }
          @case ('shops') {
            <div class="service-detail-grid">
              <article class="info-card">
                <h2>Boutiques &amp; Duty Free</h2>
                <p>
                  L’aérogare de Djerba–Zarzis dispose d’espaces Duty Free (hors-taxes) et de
                  boutiques en zone publique et sous douane (artisanat, parfumerie, presse).
                </p>
                <p><em>Les horaires d’ouverture varient selon le programme des vols.</em></p>
              </article>
              <article class="info-card">
                <h2>Banques, Change &amp; DAB</h2>
                <p>
                  Des bureaux de change et des distributeurs automatiques de billets (DAB) sont
                  accessibles dans le hall du terminal.
                </p>
              </article>
            </div>
          }
          @case ('restaurants') {
            <div class="service-detail-grid">
              <article class="info-card">
                <h2>Cafés &amp; Restauration</h2>
                <p>
                  Des points de restauration rapide et cafés sont disponibles dans le hall public
                  ainsi qu’en salle d’embarquement.
                </p>
              </article>
              <article class="info-card">
                <h2>Salons d’accueil</h2>
                <p>
                  Un salon d’accueil (VIP / Affaires) est présent dans le terminal pour les
                  passagers éligibles selon les conditions de leur compagnie aérienne.
                </p>
              </article>
            </div>
          }
          @default {
            <div class="service-detail-grid">
              <a routerLink="/services/parking" class="info-card link-card">
                <app-icon name="car-front" [size]="22" />
                <h2>{{ 'services.parking' | t }}</h2>
                <p>{{ 'services.parkingDesc' | t }}</p>
              </a>
              <a routerLink="/services/transport" class="info-card link-card">
                <app-icon name="map-pin" [size]="22" />
                <h2>{{ 'services.transport' | t }}</h2>
                <p>{{ 'services.transportDesc' | t }}</p>
              </a>
              <a routerLink="/services/baggage" class="info-card link-card">
                <app-icon name="luggage" [size]="22" />
                <h2>{{ 'services.baggage' | t }}</h2>
                <p>{{ 'services.baggageDesc' | t }}</p>
              </a>
              <a routerLink="/services/assistance" class="info-card link-card">
                <app-icon name="accessibility" [size]="22" />
                <h2>{{ 'services.assistance' | t }}</h2>
                <p>{{ 'services.assistanceDesc' | t }}</p>
              </a>
            </div>
          }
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
      .subnav {
        display: flex;
        flex-wrap: wrap;
        gap: 8px;
        margin-bottom: 24px;
      }
      .subnav a {
        padding: 8px 14px;
        border-radius: 6px;
        border: 1px solid var(--dje-border);
        background: var(--dje-white);
        color: var(--dje-ink);
        text-decoration: none;
        font-weight: 600;
        font-size: 13.5px;
      }
      .subnav a.active {
        background: var(--dje-navy);
        border-color: var(--dje-navy);
        color: #fff;
      }
      .service-detail-grid {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: 20px;
      }
      .info-card {
        background: var(--dje-white);
        border: 1px solid var(--dje-border);
        border-radius: 10px;
        padding: 24px;
        display: flex;
        flex-direction: column;
        gap: 12px;
      }
      .link-card {
        text-decoration: none;
        color: inherit;
      }
      .link-card:hover {
        border-color: var(--dje-turquoise);
      }
      .info-card h2 {
        margin: 0;
        font-size: 19px;
        color: var(--dje-navy);
      }
      .info-card p {
        margin: 0;
        color: var(--dje-muted);
        line-height: 1.6;
      }
      .info-card ul {
        margin: 0;
        padding-inline-start: 18px;
        color: var(--dje-ink);
        display: grid;
        gap: 6px;
      }
      @media (max-width: 720px) {
        .service-detail-grid {
          grid-template-columns: 1fr;
        }
      }
    `,
  ],
})
export class PublicServices implements OnInit {
  private readonly route = inject(ActivatedRoute);
  protected readonly topic = signal<ServiceTopic>('overview');

  ngOnInit(): void {
    this.route.data.subscribe((data) => {
      this.topic.set((data['topic'] as ServiceTopic) ?? 'overview');
    });
  }
}
