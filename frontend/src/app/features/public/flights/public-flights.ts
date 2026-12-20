import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';

import { TranslatePipe } from '../../../core/i18n/t.pipe';
import { Icon } from '../../../shared/components/icon/icon';
import {
  PublicAirportService,
  PublicCompagnie,
  PublicVol,
  flightStatusClass,
} from '../services/public-airport.service';

@Component({
  selector: 'app-public-flights',
  imports: [RouterLink, FormsModule, DatePipe, Icon, TranslatePipe],
  templateUrl: './public-flights.html',
  styleUrl: './public-flights.css',
})
export class PublicFlights implements OnInit {
  private readonly api = inject(PublicAirportService);
  private readonly route = inject(ActivatedRoute);

  protected readonly flights = signal<PublicVol[]>([]);
  protected readonly airlines = signal<PublicCompagnie[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal(false);

  protected direction: 'DEPART' | 'ARRIVEE' | 'ALL' = 'ALL';
  protected q = '';
  protected compagnie = '';
  protected statut = '';
  protected date = '';

  protected readonly statusClass = flightStatusClass;

  ngOnInit(): void {
    const qp = this.route.snapshot.queryParamMap;
    const dir = qp.get('direction');
    if (dir === 'DEPART' || dir === 'ARRIVEE' || dir === 'ALL') {
      this.direction = dir;
    }
    this.q = qp.get('q') ?? '';
    this.compagnie = qp.get('compagnie') ?? '';
    this.statut = qp.get('statut') ?? '';
    this.date = qp.get('date') ?? '';

    this.api.getAirlines(true).subscribe({
      next: (data) => this.airlines.set(data),
      error: () => this.airlines.set([]),
    });

    this.loadFlights();
  }

  protected loadFlights(): void {
    this.loading.set(true);
    this.error.set(false);
    this.api
      .getFlights(
        {
          direction: this.direction,
          q: this.q,
          compagnie: this.compagnie,
          statut: this.statut,
          date: this.date,
        },
        true,
      )
      .subscribe({
        next: (data) => {
          this.flights.set(data);
          this.loading.set(false);
        },
        error: () => {
          this.error.set(true);
          this.loading.set(false);
        },
      });
  }

  protected setDirection(dir: 'DEPART' | 'ARRIVEE' | 'ALL'): void {
    this.direction = dir;
    this.loadFlights();
  }

  protected resetFilters(): void {
    this.direction = 'ALL';
    this.q = '';
    this.compagnie = '';
    this.statut = '';
    this.date = '';
    this.loadFlights();
  }

  protected canBook(flight: PublicVol): boolean {
    return flight.statut === 'PROGRAMME' || flight.statut === 'RETARDE';
  }
}
