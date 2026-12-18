import { DatePipe, DecimalPipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { AuthService } from '../../core/auth/auth.service';
import { API_BASE_URL } from '../../core/config/api.config';
import { ToastService } from '../../core/services/toast.service';
import { Icon } from '../../shared/components/icon/icon';
import { Bagage } from '../passengers/models/bagage.model';
import { Passager } from '../passengers/models/passager.model';
import { Reclamation } from '../passengers/models/reclamation.model';
import { Reservation, ReservationDetail } from '../passengers/models/reservation.model';

interface PassengerOverview {
  passager: Passager;
  upcomingCount: number;
  pastCount: number;
  baggageCount: number;
  nextTrip: ReservationDetail | null;
  upcoming: Reservation[];
  past: Reservation[];
}

@Component({
  selector: 'app-passenger-portal',
  imports: [RouterLink, ReactiveFormsModule, DatePipe, DecimalPipe, Icon],
  templateUrl: './passenger-portal.html',
  styleUrl: './passenger-portal.css',
})
export class PassengerPortal implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly toast = inject(ToastService);

  private readonly baseUrl = `${API_BASE_URL}/passenger-portal`;

  protected readonly tab = signal<'overview' | 'bookings' | 'baggage' | 'complaints'>('overview');
  protected readonly loading = signal(true);
  protected readonly error = signal(false);
  protected readonly overview = signal<PassengerOverview | null>(null);
  protected readonly selectedBooking = signal<ReservationDetail | null>(null);
  protected readonly bags = signal<Bagage[]>([]);
  protected readonly complaints = signal<Reclamation[]>([]);
  protected readonly submittingComplaint = signal(false);

  protected readonly complaintForm = this.fb.nonNullable.group({
    reservationId: [''],
    categorie: ['SERVICE' as 'BAGAGE' | 'VOL' | 'SERVICE' | 'AUTRE'],
    sujet: ['', [Validators.required, Validators.maxLength(150)]],
    description: ['', [Validators.required, Validators.maxLength(2000)]],
  });

  ngOnInit(): void {
    this.loadAll();
  }

  protected loadAll(): void {
    this.loading.set(true);
    this.error.set(false);
    this.http.get<PassengerOverview>(`${this.baseUrl}/overview`).subscribe({
      next: (data) => {
        this.overview.set(data);
        this.selectedBooking.set(data.nextTrip);
        this.loading.set(false);
      },
      error: () => {
        this.error.set(true);
        this.loading.set(false);
      },
    });
    this.http.get<Bagage[]>(`${this.baseUrl}/bagages`).subscribe({
      next: (b) => this.bags.set(b),
      error: () => this.bags.set([]),
    });
    this.http.get<Reclamation[]>(`${this.baseUrl}/reclamations`).subscribe({
      next: (c) => this.complaints.set(c),
      error: () => this.complaints.set([]),
    });
  }

  protected openBooking(id: number): void {
    this.http.get<ReservationDetail>(`${this.baseUrl}/bookings/${id}`).subscribe({
      next: (detail) => {
        this.selectedBooking.set(detail);
        this.tab.set('bookings');
      },
    });
  }

  protected checkIn(billetId: number): void {
    this.http.post(`${this.baseUrl}/billets/${billetId}/enregistrement`, {}).subscribe({
      next: () => {
        this.toast.success('Enregistrement en ligne effectué.');
        this.loadAll();
      },
    });
  }

  protected cancelBooking(id: number): void {
    this.http.post(`${this.baseUrl}/bookings/${id}/cancel`, {}).subscribe({
      next: () => {
        this.toast.success('Réservation annulée.');
        this.loadAll();
      },
    });
  }

  protected submitComplaint(): void {
    if (this.complaintForm.invalid || this.submittingComplaint()) return;
    this.submittingComplaint.set(true);
    const raw = this.complaintForm.getRawValue();
    this.http
      .post<Reclamation>(`${this.baseUrl}/reclamations`, {
        reservationId: raw.reservationId ? Number(raw.reservationId) : null,
        bagageId: null,
        categorie: raw.categorie,
        sujet: raw.sujet.trim(),
        description: raw.description.trim(),
      })
      .subscribe({
        next: () => {
          this.toast.success('Réclamation enregistrée.');
          this.complaintForm.reset({ categorie: 'SERVICE' });
          this.submittingComplaint.set(false);
          this.loadAll();
        },
        error: () => {
          this.submittingComplaint.set(false);
        },
      });
  }

  protected logout(): void {
    this.auth.logout();
  }
}
