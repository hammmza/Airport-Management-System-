import { DecimalPipe } from '@angular/common';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { API_BASE_URL } from '../../../core/config/api.config';
import { Icon } from '../../../shared/components/icon/icon';

interface DailyFlightPoint {
  date: string;
  departures: number;
  arrivals: number;
  delayed: number;
  cancelled: number;
}

interface HourlyDemandPoint {
  hour: string;
  arrivals: number;
  departures: number;
}

interface TurnaroundRow {
  flight: string;
  airlineCode: string;
  scheduledTime: string;
  estimatedTime: string;
  route: string;
  aircraftType: string;
  registration: string;
  status: string;
  terminal: string;
  stand: string;
  gate: string;
  paxBoarded: number;
  paxRemaining: number;
  paxPct: number;
}

interface LabelCount {
  label: string;
  count: number;
}

interface AirlineMetric {
  codeIata: string;
  nom: string;
  flights: number;
  delayed: number;
  passengers: number;
  occupancyPct: number;
}

interface RouteMetric {
  route: string;
  flights: number;
}

interface AnalyticsOverview {
  days: number;
  totalFlights: number;
  flightsDeltaPct: number;
  departures: number;
  arrivals: number;
  delayedFlights: number;
  cancelledFlights: number;
  onTimeRatePct: number;
  totalPassengers: number;
  totalReservations: number;
  confirmedReservations: number;
  avgOccupancyPct: number;
  checkedInCount: number;
  totalBaggage: number;
  lostBaggage: number;
  assistanceCount: number;
  complaintsCount: number;
  dailyFlights: DailyFlightPoint[];
  statusDistribution: LabelCount[];
  airlinePerformance: AirlineMetric[];
  topRoutes: RouteMetric[];
  baggageBreakdown: LabelCount[];
  hourlyDemand?: HourlyDemandPoint[];
  turnarounds?: TurnaroundRow[];
}

@Component({
  selector: 'app-staff-dashboard',
  imports: [RouterLink, FormsModule, DecimalPipe, Icon],
  templateUrl: './staff-dashboard.html',
  styleUrl: './staff-dashboard.css',
})
export class StaffDashboard implements OnInit {
  private readonly http = inject(HttpClient);

  protected readonly loading = signal(true);
  protected readonly error = signal(false);
  protected readonly data = signal<AnalyticsOverview | null>(null);

  protected days = 30;
  protected airline = '';
  protected status = '';
  protected destination = '';

  protected readonly maxHourlyArr = computed(() => {
    const pts = this.data()?.hourlyDemand ?? [];
    return Math.max(1, ...pts.map((p) => p.arrivals));
  });

  protected readonly maxHourlyDep = computed(() => {
    const pts = this.data()?.hourlyDemand ?? [];
    return Math.max(1, ...pts.map((p) => p.departures));
  });

  protected readonly maxRouteFlights = computed(() => {
    const routes = this.data()?.topRoutes ?? [];
    return Math.max(1, ...routes.map((r) => r.flights));
  });

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.loading.set(true);
    this.error.set(false);
    let params = new HttpParams().set('days', String(this.days));
    if (this.airline.trim()) params = params.set('airline', this.airline.trim());
    if (this.status.trim()) params = params.set('status', this.status.trim());
    if (this.destination.trim()) params = params.set('destination', this.destination.trim());

    this.http.get<AnalyticsOverview>(`${API_BASE_URL}/analytics/overview`, { params }).subscribe({
      next: (res) => {
        this.data.set(res);
        this.loading.set(false);
      },
      error: () => {
        this.error.set(true);
        this.loading.set(false);
      },
    });
  }

  protected setDays(d: number): void {
    this.days = d;
    this.load();
  }

  protected exportCsv(): void {
    window.open(`${API_BASE_URL}/analytics/export.csv?days=${this.days}`, '_blank');
  }

  protected statusBadgeClass(st: string): string {
    switch (st) {
      case 'PROGRAMME':
      case 'ARRIVE':
        return 'st-ontime';
      case 'EMBARQUEMENT':
        return 'st-boarding';
      case 'RETARDE':
        return 'st-delayed';
      case 'ANNULE':
        return 'st-cancelled';
      default:
        return 'st-ontime';
    }
  }
}
