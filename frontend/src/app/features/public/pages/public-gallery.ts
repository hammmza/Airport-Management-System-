import { Component, OnInit, computed, inject, signal } from '@angular/core';

import { I18nService } from '../../../core/i18n/i18n.service';
import { TranslatePipe } from '../../../core/i18n/t.pipe';
import { CmsMediaItem, PublicAirportService } from '../services/public-airport.service';

const FALLBACK_MEDIA: CmsMediaItem[] = [
  {
    id: 1,
    category: 'AIRPORT',
    titleFr: 'Aérogare Djerba–Zarzis (DJE)',
    titleEn: 'Djerba–Zarzis Terminal Exterior',
    titleAr: 'مبنى مطار جربة جرجيس',
    captionFr: 'Façade extérieure de l’aérogare passagers de Djerba–Zarzis.',
    captionEn: 'Exterior view of Djerba–Zarzis International Airport terminal.',
    captionAr: 'الواجهة الخارجية لمحطة المسافرين بمطار جربة جرجيس.',
    imageUrl: '/images/verified/dje-airport-terminal.jpg',
    sourceAttribution: 'Wikimedia Commons (CC BY-SA)',
  },
  {
    id: 2,
    category: 'AIRPORT',
    titleFr: 'Aire de trafic et opérations DJE',
    titleEn: 'DJE Airport Apron & Aircraft',
    titleAr: 'ساحة الطائرات بمطار جربة',
    captionFr: 'Appareils et opérations au sol sur le tarmac de Djerba–Zarzis.',
    captionEn: 'Aircraft and ground operations on the Djerba–Zarzis apron.',
    captionAr: 'طائرات وعمليات أرضية على مدرج مطار جربة جرجيس.',
    imageUrl: '/images/verified/dje-airport-apron.jpg',
    sourceAttribution: 'Wikimedia Commons (CC BY-SA)',
  },
  {
    id: 3,
    category: 'DESTINATION',
    titleFr: 'L’île de Djerba vue de l’espace',
    titleEn: 'Djerba Island from Space',
    titleAr: 'جزيرة جربة من الفضاء',
    captionFr: 'Vue satellitaire authentique de l’île de Djerba (NASA).',
    captionEn: 'Authentic NASA satellite view of Djerba Island, Tunisia.',
    captionAr: 'صورة فضائية حقيقية لجزيرة جربة التونسية.',
    imageUrl: '/images/verified/djerba-island-nasa.jpg',
    sourceAttribution: 'NASA Earth Observatory (Public Domain)',
  },
  {
    id: 4,
    category: 'DESTINATION',
    titleFr: 'Erriadh & Djerbahood',
    titleEn: 'Erriadh & Djerbahood',
    titleAr: 'الرياض وجربة هود',
    captionFr: 'Ruelles blanches traditionnelles et art mural à Erriadh.',
    captionEn: 'Traditional whitewashed alleys and street art in Erriadh.',
    captionAr: 'الأزقة البيضاء التقليدية والفنون الجدارية في الرياض.',
    imageUrl: '/images/verified/djerba-erriadh.jpg',
    sourceAttribution: 'Wikimedia Commons (CC BY-SA)',
  },
  {
    id: 5,
    category: 'DESTINATION',
    titleFr: 'Patrimoine de Guellala',
    titleEn: 'Guellala Heritage',
    titleAr: 'تراث قلالة',
    captionFr: 'Architecture et poterie traditionnelle de Guellala.',
    captionEn: 'Traditional pottery heritage and architecture in Guellala.',
    captionAr: 'التراث والفخار التقليدي في قلالة.',
    imageUrl: '/images/verified/djerba-guellala.jpg',
    sourceAttribution: 'Wikimedia Commons (CC BY-SA)',
  },
  {
    id: 6,
    category: 'DESTINATION',
    titleFr: 'Littoral de Sidi Yeti',
    titleEn: 'Sidi Yeti Coastline',
    titleAr: 'ساحل سيدي يتي',
    captionFr: 'Côte méditerranéenne et eaux turquoise de Djerba.',
    captionEn: 'Mediterranean coastline and turquoise waters of Djerba.',
    captionAr: 'الساحل المتوسطي والمياه الفيروزية في جربة.',
    imageUrl: '/images/verified/djerba-sidi-yeti.jpg',
    sourceAttribution: 'Wikimedia Commons (CC BY-SA)',
  },
  {
    id: 7,
    category: 'DESTINATION',
    titleFr: 'Felouques de Djerba',
    titleEn: 'Traditional Felouques',
    titleAr: 'فلوكة جربة التقليدية',
    captionFr: 'Embarcations traditionnelles au large de Djerba.',
    captionEn: 'Traditional coastal boats off the shore of Djerba.',
    captionAr: 'قوارب تقليدية قبالة سواحل جربة.',
    imageUrl: '/images/verified/djerba-felouques.jpg',
    sourceAttribution: 'Wikimedia Commons (CC BY-SA)',
  },
];

@Component({
  selector: 'app-public-gallery',
  imports: [TranslatePipe],
  template: `
    <section class="page-banner">
      <div class="dje-container">
        <span class="dje-eyebrow">{{ 'gallery.eyebrow' | t }}</span>
        <h1>{{ 'gallery.title' | t }}</h1>
        <p>{{ 'gallery.subtitle' | t }}</p>
      </div>
    </section>

    <section class="dje-section">
      <div class="dje-container">
        <div class="tabs">
          <button
            type="button"
            class="tab-btn"
            [class.active]="filter() === 'ALL'"
            (click)="filter.set('ALL')"
          >
            Toutes
          </button>
          <button
            type="button"
            class="tab-btn"
            [class.active]="filter() === 'AIRPORT'"
            (click)="filter.set('AIRPORT')"
          >
            {{ 'gallery.airportTab' | t }}
          </button>
          <button
            type="button"
            class="tab-btn"
            [class.active]="filter() === 'DESTINATION'"
            (click)="filter.set('DESTINATION')"
          >
            {{ 'gallery.destinationTab' | t }}
          </button>
        </div>

        <div class="media-grid">
          @for (item of filtered(); track item.id) {
            <figure class="media-card">
              <img [src]="item.imageUrl" [alt]="titleOf(item)" loading="lazy" />
              <figcaption>
                <span class="cat-badge">
                  {{ item.category === 'AIRPORT' ? ('gallery.airportTab' | t) : ('gallery.destinationTab' | t) }}
                </span>
                <h2>{{ titleOf(item) }}</h2>
                <p>{{ captionOf(item) }}</p>
                <small>{{ item.sourceAttribution }}</small>
              </figcaption>
            </figure>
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
      .tabs {
        display: flex;
        flex-wrap: wrap;
        gap: 8px;
        margin-bottom: 24px;
      }
      .tab-btn {
        border: 1px solid var(--dje-border);
        background: var(--dje-white);
        padding: 8px 16px;
        border-radius: 6px;
        font-weight: 600;
        cursor: pointer;
      }
      .tab-btn.active {
        background: var(--dje-navy);
        border-color: var(--dje-navy);
        color: #fff;
      }
      .media-grid {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 18px;
      }
      .media-card {
        margin: 0;
        background: var(--dje-white);
        border: 1px solid var(--dje-border);
        border-radius: 10px;
        overflow: hidden;
      }
      .media-card img {
        width: 100%;
        aspect-ratio: 16 / 10;
        object-fit: cover;
        display: block;
      }
      .media-card figcaption {
        padding: 16px;
      }
      .cat-badge {
        display: inline-block;
        padding: 2px 8px;
        border-radius: 4px;
        background: var(--dje-turquoise-soft);
        color: var(--dje-turquoise-hover);
        font-size: 11px;
        font-weight: 700;
        margin-bottom: 8px;
      }
      .media-card h2 {
        margin: 0 0 6px;
        font-size: 17px;
        color: var(--dje-navy);
      }
      .media-card p {
        margin: 0 0 8px;
        font-size: 13.5px;
        color: var(--dje-muted);
        line-height: 1.5;
      }
      .media-card small {
        font-size: 11.5px;
        color: var(--dje-muted);
      }
      @media (max-width: 900px) {
        .media-grid {
          grid-template-columns: repeat(2, 1fr);
        }
      }
      @media (max-width: 600px) {
        .media-grid {
          grid-template-columns: 1fr;
        }
      }
    `,
  ],
})
export class PublicGallery implements OnInit {
  private readonly api = inject(PublicAirportService);
  private readonly i18n = inject(I18nService);

  protected readonly items = signal<CmsMediaItem[]>(FALLBACK_MEDIA);
  protected readonly filter = signal<'ALL' | 'AIRPORT' | 'DESTINATION'>('ALL');

  protected readonly filtered = computed(() => {
    const f = this.filter();
    const list = this.items();
    return f === 'ALL' ? list : list.filter((i) => i.category === f);
  });

  ngOnInit(): void {
    this.api.getCmsGallery(true).subscribe({
      next: (data) => {
        if (data.length > 0) {
          this.items.set(data);
        }
      },
      error: () => {
        // Keep verified fallback
      },
    });
  }

  protected titleOf(item: CmsMediaItem): string {
    const lang = this.i18n.lang();
    if (lang === 'en') return item.titleEn;
    if (lang === 'ar') return item.titleAr;
    return item.titleFr;
  }

  protected captionOf(item: CmsMediaItem): string {
    const lang = this.i18n.lang();
    if (lang === 'en') return item.captionEn ?? '';
    if (lang === 'ar') return item.captionAr ?? '';
    return item.captionFr ?? '';
  }
}
