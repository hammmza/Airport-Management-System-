import { Component, OnInit, inject, input, signal } from '@angular/core';

import { Skeleton } from '../../components/skeleton/skeleton';
import { StateMessage } from '../../components/state-message/state-message';
import { CrudApiService } from '../crud-api.service';

/** One figure of a dashboard (Java record common/crud/Indicateur). */
export interface Indicateur {
  libelle: string;
  valeur: string;
  detail: string | null;
  ton: 'info' | 'success' | 'warning' | 'danger' | 'neutral';
}

/**
 * Dashboard cards loaded from an endpoint that answers Indicateur[]:
 *   <app-indicateurs endpoint="/operations/tableau-de-bord" />
 */
@Component({
  selector: 'app-indicateurs',
  imports: [Skeleton, StateMessage],
  template: `
    @if (loading()) {
      <app-skeleton [rows]="2" label="Chargement des indicateurs…" />
    } @else if (error()) {
      <app-state-message kind="error" title="Indicateurs indisponibles" />
    } @else {
      <ul class="cards">
        @for (item of items(); track item.libelle) {
          <li class="card indicator" [class]="'tone-' + item.ton">
            <span class="label">{{ item.libelle }}</span>
            <strong class="value">{{ item.valeur }}</strong>
            @if (item.detail) {
              <span class="detail">{{ item.detail }}</span>
            }
          </li>
        }
      </ul>
    }
  `,
  styles: `
    .cards {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
      gap: var(--space-3);
      margin: 0 0 var(--space-5);
      padding: 0;
      list-style: none;
    }

    .indicator {
      display: flex;
      flex-direction: column;
      gap: 4px;
      border-left: 4px solid var(--neutral);
    }

    .label,
    .detail {
      color: var(--ink-muted);
      font-size: var(--text-sm);
    }

    .detail {
      font-size: var(--text-xs);
    }

    .value {
      font-size: var(--text-xl);
    }

    .tone-info {
      border-left-color: var(--info);
    }

    .tone-success {
      border-left-color: var(--success);
    }

    .tone-warning {
      border-left-color: var(--warning);
    }

    .tone-danger {
      border-left-color: var(--danger);
    }
  `,
})
export class Indicateurs implements OnInit {
  private readonly api = inject(CrudApiService);

  readonly endpoint = input.required<string>();

  protected readonly items = signal<Indicateur[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal(false);

  ngOnInit(): void {
    this.api.get<Indicateur[]>(this.endpoint()).subscribe({
      next: (items) => {
        this.items.set(items);
        this.loading.set(false);
      },
      error: () => {
        this.error.set(true);
        this.loading.set(false);
      },
    });
  }
}
