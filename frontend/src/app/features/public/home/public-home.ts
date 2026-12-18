import { DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { TranslatePipe } from '../../../core/i18n/t.pipe';
import { Icon } from '../../../shared/components/icon/icon';
import {
  PublicAnnonce,
  PublicAirportService,
  PublicCompagnie,
  PublicVol,
  flightStatusClass,
} from '../services/public-airport.service';

@Component({
  selector: 'app-public-home',
  imports: [RouterLink, FormsModule, DatePipe, Icon, TranslatePipe],
  templateUrl: './public-home.html',
  styleUrl: './public-home.css',
})
export class PublicHome implements OnInit {
  private readonly api = inject(PublicAirportService);
  private readonly router = inject(Router);

  protected readonly flights = signal<PublicVol[]>([]);
  protected readonly airlines = signal<PublicCompagnie[]>([]);
  protected readonly announcements = signal<PublicAnnonce[]>([]);
  protected readonly loadingFlights = signal(true);
  protected readonly flightsError = signal(false);

  // Search bar state
  protected direction: 'DEPART' | 'ARRIVEE' | 'ALL' = 'DEPART';
  protected searchQuery = '';
  protected selectedAirline = '';
  protected searchDate = '';

  // Preview board tab
  protected readonly boardTab = signal<'DEPART' | 'ARRIVEE' | 'ALERTS'>('DEPART');
  protected readonly galleryTab = signal<'AIRPORT' | 'DESTINATION'>('AIRPORT');

  protected readonly previewFlights = computed(() => {
    const tab = this.boardTab();
    const list = this.flights();
    if (tab === 'ALERTS') {
      return list
        .filter((f) => ['RETARDE', 'EMBARQUEMENT', 'ANNULE'].includes(f.statut))
        .slice(0, 6);
    }
    return list.filter((f) => f.direction === tab).slice(0, 6);
  });

  protected readonly dataMode = computed<'DEMO' | 'UNAVAILABLE'>(() =>
    this.flightsError() ? 'UNAVAILABLE' : 'DEMO',
  );

  protected readonly journeySteps = [
    {
      step: '01',
      title: 'Avant le départ',
      detail: 'Vérifiez le statut de votre vol et préparez vos documents de voyage.',
    },
    {
      step: '02',
      title: 'Arrivée à Mellita',
      detail: 'Accès direct face au terminal unique (9 km à l’ouest de Houmt Souk).',
    },
    {
      step: '03',
      title: 'Enregistrement & Bagages',
      detail: 'Comptoirs d’enregistrement et dépose bagages selon les règles de votre compagnie.',
    },
    {
      step: '04',
      title: 'Sûreté & Passeports',
      detail: 'Contrôle de sûreté et formalités frontalières avant la salle d’embarquement.',
    },
    {
      step: '05',
      title: 'Embarquement & Arrivée',
      detail: 'Duty Free, cafés, salons en zone réservée puis livraison bagages et taxis à l’arrivée.',
    },
  ];

  protected readonly statusClass = flightStatusClass;

  ngOnInit(): void {
    this.loadFlights();
    this.api.getAirlines(true).subscribe({
      next: (data) => this.airlines.set(data),
      error: () => this.airlines.set([]),
    });
    this.api.getActiveAnnouncements(true).subscribe({
      next: (data) => this.announcements.set(data.slice(0, 3)),
      error: () => this.announcements.set([]),
    });
  }

  protected loadFlights(): void {
    this.loadingFlights.set(true);
    this.flightsError.set(false);
    this.api.getFlights({}, true).subscribe({
      next: (data) => {
        this.flights.set(data);
        this.loadingFlights.set(false);
      },
      error: () => {
        this.flightsError.set(true);
        this.loadingFlights.set(false);
      },
    });
  }

  protected submitSearch(): void {
    const queryParams: Record<string, string> = {};
    if (this.direction && this.direction !== 'ALL') {
      queryParams['direction'] = this.direction;
    }
    if (this.searchQuery.trim()) {
      queryParams['q'] = this.searchQuery.trim();
    }
    if (this.selectedAirline) {
      queryParams['compagnie'] = this.selectedAirline;
    }
    if (this.searchDate) {
      queryParams['date'] = this.searchDate;
    }
    void this.router.navigate(['/flights'], { queryParams });
  }
}
