import { HttpClient } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { API_BASE_URL } from '../../../core/config/api.config';
import { ToastService } from '../../../core/services/toast.service';
import {
  CmsContentBlock,
  CmsFaqItem,
  CmsMediaItem,
} from '../../public/services/public-airport.service';

@Component({
  selector: 'app-staff-cms',
  imports: [FormsModule],
  template: `
    <div class="cms-head">
      <h1>Gestion du contenu public (CMS)</h1>
      <p>Modifiez les blocs multilingues, la FAQ et la galerie photo sans toucher au code.</p>
    </div>

    <div class="cms-tabs">
      <button type="button" [class.active]="tab() === 'blocks'" (click)="tab.set('blocks')">
        Blocs éditoriaux ({{ blocks().length }})
      </button>
      <button type="button" [class.active]="tab() === 'faqs'" (click)="tab.set('faqs')">
        FAQ ({{ faqs().length }})
      </button>
      <button type="button" [class.active]="tab() === 'media'" (click)="tab.set('media')">
        Galerie photo ({{ media().length }})
      </button>
    </div>

    @switch (tab()) {
      @case ('blocks') {
        <div class="cms-grid">
          @for (b of blocks(); track b.id) {
            <article class="card cms-card">
              <div class="cms-meta">
                <strong>{{ b.sectionKey }}</strong>
                <span class="badge badge-info">{{ b.locale.toUpperCase() }}</span>
              </div>
              <label>
                Titre
                <input type="text" [(ngModel)]="b.title" />
              </label>
              <label>
                Sous-titre
                <input type="text" [(ngModel)]="b.subtitle" />
              </label>
              <label>
                Contenu
                <textarea rows="3" [(ngModel)]="b.body"></textarea>
              </label>
              <button type="button" class="btn btn-primary" (click)="saveBlock(b)">
                Enregistrer
              </button>
            </article>
          }
        </div>
      }

      @case ('faqs') {
        <div class="card">
          <h2>Questions fréquentes publiées</h2>
          <div class="table-wrapper">
            <table class="table">
              <thead>
                <tr>
                  <th>Langue</th>
                  <th>Catégorie</th>
                  <th>Question</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                @for (f of faqs(); track f.id) {
                  <tr>
                    <td class="dje-mono">{{ f.locale.toUpperCase() }}</td>
                    <td>{{ f.category }}</td>
                    <td>{{ f.question }}</td>
                    <td>
                      <button type="button" class="btn btn-ghost" (click)="deleteFaq(f.id)">
                        Supprimer
                      </button>
                    </td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        </div>
      }

      @case ('media') {
        <div class="cms-grid">
          @for (m of media(); track m.id) {
            <article class="card cms-card">
              <img [src]="m.imageUrl" [alt]="m.titleFr" class="cms-thumb" />
              <span class="badge badge-info">{{ m.category }}</span>
              <h3>{{ m.titleFr }}</h3>
              <small>{{ m.sourceAttribution }}</small>
            </article>
          }
        </div>
      }
    }
  `,
  styles: [
    `
      .cms-head {
        margin-bottom: 20px;
      }
      .cms-head h1 {
        margin: 0 0 4px;
        color: var(--navy-900);
      }
      .cms-head p {
        margin: 0;
        color: var(--ink-muted);
      }
      .cms-tabs {
        display: flex;
        gap: 8px;
        margin-bottom: 18px;
        flex-wrap: wrap;
      }
      .cms-tabs button {
        border: 1px solid var(--line);
        background: var(--surface);
        padding: 8px 16px;
        border-radius: 6px;
        font-weight: 600;
        cursor: pointer;
      }
      .cms-tabs button.active {
        background: var(--navy-900);
        border-color: var(--navy-900);
        color: #fff;
      }
      .cms-grid {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: 16px;
      }
      .cms-card {
        display: grid;
        gap: 10px;
      }
      .cms-meta {
        display: flex;
        justify-content: space-between;
        align-items: center;
      }
      .cms-card label {
        display: grid;
        gap: 4px;
        font-size: 13px;
        font-weight: 600;
      }
      .cms-card input,
      .cms-card textarea {
        padding: 8px 10px;
        border: 1px solid var(--line);
        border-radius: 6px;
        font-family: inherit;
      }
      .cms-thumb {
        width: 100%;
        aspect-ratio: 16 / 9;
        object-fit: cover;
        border-radius: 6px;
      }
      @media (max-width: 768px) {
        .cms-grid {
          grid-template-columns: 1fr;
        }
      }
    `,
  ],
})
export class StaffCms implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly toast = inject(ToastService);

  protected readonly tab = signal<'blocks' | 'faqs' | 'media'>('blocks');
  protected readonly blocks = signal<CmsContentBlock[]>([]);
  protected readonly faqs = signal<CmsFaqItem[]>([]);
  protected readonly media = signal<CmsMediaItem[]>([]);

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.http.get<CmsContentBlock[]>(`${API_BASE_URL}/cms/blocks`).subscribe({
      next: (d) => this.blocks.set(d),
    });
    this.http.get<CmsFaqItem[]>(`${API_BASE_URL}/cms/faqs`).subscribe({
      next: (d) => this.faqs.set(d),
    });
    this.http.get<CmsMediaItem[]>(`${API_BASE_URL}/cms/gallery`).subscribe({
      next: (d) => this.media.set(d),
    });
  }

  protected saveBlock(b: CmsContentBlock): void {
    this.http
      .put(`${API_BASE_URL}/cms/blocks/${b.id}`, {
        title: b.title,
        subtitle: b.subtitle,
        body: b.body,
      })
      .subscribe({
        next: () => this.toast.success('Bloc mis à jour.'),
      });
  }

  protected deleteFaq(id: number): void {
    this.http.delete(`${API_BASE_URL}/cms/faqs/${id}`).subscribe({
      next: () => {
        this.toast.success('Question supprimée.');
        this.load();
      },
    });
  }
}
