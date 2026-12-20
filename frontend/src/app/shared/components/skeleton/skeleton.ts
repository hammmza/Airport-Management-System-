import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

/**
 * Grey placeholder lines shown while a list is loading ("skeleton").
 * The user sees the shape of the content that is coming, instead of an empty page.
 *
 *   <app-skeleton label="Chargement des passagers…" />
 *   <app-skeleton [rows]="3" label="Chargement…" />
 *
 * Screen readers do not read the grey lines: they read the label (role="status").
 */
@Component({
  selector: 'app-skeleton',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="skeleton" role="status">
      <span class="sr-only">{{ label() }}</span>
      @for (row of rowList(); track row) {
        <div class="skeleton-row" aria-hidden="true">
          <span class="bar bar-wide"></span>
          <span class="bar"></span>
          <span class="bar bar-short"></span>
        </div>
      }
    </div>
  `,
  styles: `
    .skeleton {
      display: flex;
      flex-direction: column;
      gap: var(--space-3);
      padding: var(--space-4) 0;
    }

    .skeleton-row {
      display: grid;
      grid-template-columns: 2fr 3fr 1fr;
      gap: var(--space-4);
    }

    .bar {
      height: 14px;
      border-radius: var(--radius-sm);
      background: linear-gradient(
        90deg,
        var(--neutral-soft) 25%,
        var(--surface-muted) 50%,
        var(--neutral-soft) 75%
      );
      background-size: 200% 100%;
      animation: shimmer 1.2s ease-in-out infinite;
    }

    .bar-wide {
      width: 90%;
    }

    .bar-short {
      width: 60%;
    }

    @keyframes shimmer {
      from {
        background-position: 200% 0;
      }
      to {
        background-position: -200% 0;
      }
    }
  `,
})
export class Skeleton {
  /** Number of placeholder lines. */
  readonly rows = input(5);
  /** Text read by screen readers. */
  readonly label = input('Chargement…');

  protected readonly rowList = computed(() => Array.from({ length: this.rows() }, (_, i) => i));
}
