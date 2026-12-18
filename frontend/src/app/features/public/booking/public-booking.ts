import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';

import { TranslatePipe } from '../../../core/i18n/t.pipe';
import { Icon } from '../../../shared/components/icon/icon';
import { ClasseVoyage, ModePaiement, Siege } from '../../passengers/models/reservation.model';
import {
  GuestBookingConfirmation,
  PublicAirportService,
  PublicVol,
} from '../services/public-airport.service';

@Component({
  selector: 'app-public-booking',
  imports: [ReactiveFormsModule, RouterLink, DatePipe, DecimalPipe, Icon, TranslatePipe],
  templateUrl: './public-booking.html',
  styleUrl: './public-booking.css',
})
export class PublicBooking implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(PublicAirportService);
  private readonly route = inject(ActivatedRoute);

  protected readonly step = signal<1 | 2 | 3 | 4>(1);
  protected readonly flights = signal<PublicVol[]>([]);
  protected readonly loadingFlights = signal(true);
  protected readonly seats = signal<Siege[]>([]);
  protected readonly loadingSeats = signal(false);
  protected readonly submitting = signal(false);
  protected readonly errorMsg = signal<string | null>(null);
  protected readonly confirmation = signal<GuestBookingConfirmation | null>(null);

  protected readonly selectedFlightId = signal<number | null>(null);
  protected readonly selectedClass = signal<ClasseVoyage>('ECONOMIQUE');
  protected readonly selectedSeatId = signal<number | null>(null);
  protected readonly paymentMode = signal<ModePaiement>('CARTE');

  private idempotencyKey = this.newIdempotencyKey();

  protected readonly selectedFlight = computed(
    () => this.flights().find((f) => f.id === this.selectedFlightId()) ?? null,
  );

  protected readonly availableSeats = computed(() => {
    const cls = this.selectedClass();
    return this.seats().filter((s) => s.classe === cls && !s.occupe);
  });

  protected readonly selectedSeat = computed(
    () => this.seats().find((s) => s.id === this.selectedSeatId()) ?? null,
  );

  protected readonly passengerForm = this.fb.nonNullable.group({
    prenom: ['', [Validators.required, Validators.maxLength(80)]],
    nom: ['', [Validators.required, Validators.maxLength(80)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
    telephone: ['', [Validators.pattern(/^$|^[+0-9 ]{8,20}$/)]],
    nationalite: ['', [Validators.maxLength(60)]],
    numeroPasseport: ['', [Validators.pattern(/^$|^[A-Z0-9]{6,20}$/)]],
  });

  ngOnInit(): void {
    const preselectedVol = Number(this.route.snapshot.queryParamMap.get('volId'));
    this.api.getFlights({}, true).subscribe({
      next: (data) => {
        const bookable = data.filter((f) => f.statut === 'PROGRAMME' || f.statut === 'RETARDE');
        this.flights.set(bookable);
        if (preselectedVol && bookable.some((f) => f.id === preselectedVol)) {
          this.selectedFlightId.set(preselectedVol);
        } else if (bookable.length > 0) {
          this.selectedFlightId.set(bookable[0].id);
        }
        this.loadingFlights.set(false);
      },
      error: () => {
        this.loadingFlights.set(false);
      },
    });
  }

  protected selectFlight(id: number): void {
    this.selectedFlightId.set(id);
    this.selectedSeatId.set(null);
    this.idempotencyKey = this.newIdempotencyKey();
  }

  protected setClass(cls: ClasseVoyage): void {
    this.selectedClass.set(cls);
    this.selectedSeatId.set(null);
  }

  protected goToStep(target: 1 | 2 | 3 | 4): void {
    this.errorMsg.set(null);
    if (target >= 2 && !this.selectedFlightId()) {
      this.errorMsg.set('Veuillez sélectionner un vol.');
      return;
    }
    if (target >= 3 && this.passengerForm.invalid) {
      this.passengerForm.markAllAsTouched();
      this.errorMsg.set('Veuillez compléter les informations du passager.');
      return;
    }
    if (target === 3 && this.selectedFlightId()) {
      this.loadSeats(this.selectedFlightId()!);
    }
    this.step.set(target);
  }

  protected confirmBooking(): void {
    if (this.submitting() || !this.selectedFlightId() || this.passengerForm.invalid) {
      return;
    }
    this.submitting.set(true);
    this.errorMsg.set(null);
    const p = this.passengerForm.getRawValue();

    this.api
      .createGuestBooking({
        volId: this.selectedFlightId()!,
        classe: this.selectedClass(),
        siegeId: this.selectedSeatId(),
        nom: p.nom.trim(),
        prenom: p.prenom.trim(),
        email: p.email.trim(),
        telephone: p.telephone.trim() || undefined,
        nationalite: p.nationalite.trim() || undefined,
        numeroPasseport: p.numeroPasseport.trim().toUpperCase() || undefined,
        modePaiement: this.paymentMode(),
        idempotencyKey: this.idempotencyKey,
      })
      .subscribe({
        next: (res) => {
          this.confirmation.set(res);
          this.submitting.set(false);
          this.step.set(4);
        },
        error: (err) => {
          this.errorMsg.set(
            err?.error?.message ?? 'La réservation n’a pas pu être finalisée. Veuillez vérifier vos données.',
          );
          this.submitting.set(false);
        },
      });
  }

  private loadSeats(volId: number): void {
    this.loadingSeats.set(true);
    this.api.getFlightSeats(volId).subscribe({
      next: (data) => {
        this.seats.set(data);
        this.loadingSeats.set(false);
      },
      error: () => {
        this.seats.set([]);
        this.loadingSeats.set(false);
      },
    });
  }

  private newIdempotencyKey(): string {
    return typeof crypto !== 'undefined' && crypto.randomUUID
      ? crypto.randomUUID()
      : `${Date.now()}-${Math.random().toString(36).slice(2, 10)}`;
  }
}
