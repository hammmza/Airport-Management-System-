import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { ConfirmService } from '../../../../core/services/confirm.service';
import { ToastService } from '../../../../core/services/toast.service';
import { PageHeader } from '../../../../shared/components/page-header/page-header';
import { Skeleton } from '../../../../shared/components/skeleton/skeleton';
import { StateMessage } from '../../../../shared/components/state-message/state-message';
import { Passager } from '../../models/passager.model';
import { PassagerService } from '../../services/passager.service';

/** Passenger list with search, edit and delete. */
@Component({
  selector: 'app-passager-list',
  imports: [FormsModule, RouterLink, PageHeader, Skeleton, StateMessage],
  templateUrl: './passager-list.html',
})
export class PassagerList implements OnInit {
  private readonly passagerService = inject(PassagerService);
  private readonly toast = inject(ToastService);
  private readonly confirm = inject(ConfirmService);

  protected readonly passagers = signal<Passager[]>([]);
  protected readonly loading = signal(true);
  /** true when the last request failed: the page shows an error with a retry button. */
  protected readonly failed = signal(false);
  /** Bound to the search input with [(ngModel)]. */
  protected recherche = '';

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.loading.set(true);
    this.failed.set(false);
    this.passagerService.getAll(this.recherche).subscribe({
      next: (passagers) => {
        this.passagers.set(passagers);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.failed.set(true);
      },
    });
  }

  protected async delete(passager: Passager): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Supprimer ce passager ?',
      message: `${passager.nomComplet} sera supprimé définitivement.`,
      confirmLabel: 'Supprimer',
      danger: true,
    });
    if (!ok) {
      return;
    }
    this.passagerService.delete(passager.id).subscribe(() => {
      this.toast.success('Passager supprimé');
      // Remove it from the list without reloading everything.
      this.passagers.update((list) => list.filter((p) => p.id !== passager.id));
    });
  }
}
