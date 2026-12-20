import { Component, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';

import { I18nService } from './core/i18n/i18n.service';
import { ConfirmDialog } from './shared/components/confirm-dialog/confirm-dialog';
import { ToastContainer } from './shared/components/toast-container/toast-container';

/**
 * Root component: renders either PublicLayout, StaffLayout, or standalone auth pages,
 * plus global toast and confirm-dialog overlays.
 */
@Component({
  selector: 'app-root',
  imports: [RouterOutlet, ToastContainer, ConfirmDialog],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  // Ensures I18nService initializes <html lang/dir> on startup.
  protected readonly i18n = inject(I18nService);
}
