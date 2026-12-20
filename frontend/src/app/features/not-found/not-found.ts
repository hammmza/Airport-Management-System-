import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

import { PageHeader } from '../../shared/components/page-header/page-header';
import { StateMessage } from '../../shared/components/state-message/state-message';

/**
 * Page shown for an unknown URL (route '**' in app.routes.ts).
 * Before, an unknown URL silently went back to the dashboard and the user
 * did not understand why; now the page says it and offers two ways out.
 */
@Component({
  selector: 'app-not-found',
  imports: [RouterLink, PageHeader, StateMessage],
  template: `
    <app-page-header title="Page introuvable" subtitle="Erreur 404" />
    <section class="card">
      <app-state-message
        kind="empty"
        icon="map-pin"
        title="Cette adresse ne correspond à aucune page"
        message="Elle n'existe pas ou a été déplacée. Vérifiez l'URL ou revenez à une page connue."
      >
        <div class="actions">
          <a class="btn btn-primary" routerLink="/">Tableau de bord</a>
          <a class="btn btn-secondary" routerLink="/passengers/vols">Vols et horaires</a>
        </div>
      </app-state-message>
    </section>
  `,
  styles: `
    .actions {
      display: flex;
      flex-wrap: wrap;
      justify-content: center;
      gap: var(--space-2);
    }
  `,
})
export class NotFound {}
