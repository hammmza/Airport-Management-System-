import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';

import { TranslatePipe } from '../../../core/i18n/t.pipe';
import { PublicAnnonce, PublicAirportService } from '../services/public-airport.service';

@Component({
  selector: 'app-public-announcements',
  imports: [DatePipe, TranslatePipe],
  template: `
    <section class="page-banner">
      <div class="dje-container">
        <span class="dje-eyebrow">Terminal Notice</span>
        <h1>{{ 'announcements.title' | t }}</h1>
        <p>{{ 'announcements.subtitle' | t }}</p>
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
        } @else if (announcements().length === 0) {
          <p class="state-msg">{{ 'announcements.empty' | t }}</p>
        } @else {
          <div class="ann-list">
            @for (item of announcements(); track item.id) {
              <article class="ann-card">
                <div class="ann-meta">
                  <span class="dje-status-pill boarding">{{ item.type }}</span>
                  <span class="dje-mono">{{ item.dateDebut | date: 'dd/MM/yyyy HH:mm' }}</span>
                </div>
                <h2>{{ item.titre }}</h2>
                <p>{{ item.contenu }}</p>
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
      .ann-list {
        display: grid;
        gap: 16px;
      }
      .ann-card {
        background: var(--dje-white);
        border: 1px solid var(--dje-border);
        border-radius: 10px;
        padding: 22px;
      }
      .ann-meta {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 10px;
        color: var(--dje-muted);
        font-size: 13px;
      }
      .ann-card h2 {
        margin: 0 0 8px;
        font-size: 18px;
        color: var(--dje-navy);
      }
      .ann-card p {
        margin: 0;
        color: var(--dje-muted);
        line-height: 1.6;
      }
      .state-msg {
        text-align: center;
        padding: 36px;
        color: var(--dje-muted);
      }
    `,
  ],
})
export class PublicAnnouncements implements OnInit {
  private readonly api = inject(PublicAirportService);

  protected readonly announcements = signal<PublicAnnonce[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal(false);

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.loading.set(true);
    this.error.set(false);
    this.api.getActiveAnnouncements(true).subscribe({
      next: (data) => {
        this.announcements.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.error.set(true);
        this.loading.set(false);
      },
    });
  }
}
