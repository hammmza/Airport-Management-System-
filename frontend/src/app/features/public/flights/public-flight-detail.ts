import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, input, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { TranslatePipe } from '../../../core/i18n/t.pipe';
import { Icon } from '../../../shared/components/icon/icon';
import {
  PublicAirportService,
  PublicVol,
  flightStatusClass,
} from '../services/public-airport.service';

@Component({
  selector: 'app-public-flight-detail',
  imports: [RouterLink, DatePipe, Icon, TranslatePipe],
  templateUrl: './public-flight-detail.html',
  styleUrl: './public-flight-detail.css',
})
export class PublicFlightDetail implements OnInit {
  private readonly api = inject(PublicAirportService);

  readonly id = input.required<string>();

  protected readonly flight = signal<PublicVol | null>(null);
  protected readonly loading = signal(true);
  protected readonly error = signal(false);

  protected readonly statusClass = flightStatusClass;

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.loading.set(true);
    this.error.set(false);
    this.api.getFlight(Number(this.id())).subscribe({
      next: (data) => {
        this.flight.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.error.set(true);
        this.loading.set(false);
      },
    });
  }

  protected canBook(f: PublicVol): boolean {
    return f.statut === 'PROGRAMME' || f.statut === 'RETARDE';
  }
}
