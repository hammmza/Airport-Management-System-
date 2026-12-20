import { HttpClient, HttpContext, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_BASE_URL } from '../../../core/config/api.config';
import { SKIP_ERROR_TOAST } from '../../../core/interceptors/http-context';
import { EspacePassager } from '../../passengers/models/espace.model';
import { ClasseVoyage, ModePaiement, Siege } from '../../passengers/models/reservation.model';

export interface PublicVol {
  id: number;
  numeroVol: string;
  compagnieCode: string;
  compagnieNom: string;
  aeroportDepart: string;
  aeroportArrivee: string;
  dateHeureDepart: string;
  dateHeureArrivee: string;
  capacite: number;
  statut: string;
  terminal: string | null;
  porte: string | null;
  direction: 'DEPART' | 'ARRIVEE' | 'TRANSIT';
}

export interface PublicCompagnie {
  id: number;
  codeIata: string;
  codeOaci: string | null;
  nom: string;
  pays: string | null;
}

export interface PublicAnnonce {
  id: number;
  titre: string;
  contenu: string;
  type: string;
  priorite: number;
  dateDebut: string;
  dateFin: string | null;
}

export interface GuestBookingPayload {
  volId: number;
  classe: ClasseVoyage;
  siegeId: number | null;
  nom: string;
  prenom: string;
  email: string;
  telephone?: string;
  dateNaissance?: string;
  nationalite?: string;
  numeroPasseport?: string;
  modePaiement: ModePaiement;
  idempotencyKey?: string;
}

export interface GuestBookingConfirmation {
  reference: string;
  numeroBillet: string;
  nomPassager: string;
  numeroVol: string;
  compagnieNom: string;
  aeroportDepart: string;
  aeroportArrivee: string;
  dateHeureDepart: string;
  classe: string;
  montant: number;
  statutReservation: string;
  siege: string | null;
  confirmee: boolean;
}

export interface PublicContactPayload {
  nom: string;
  email: string;
  categorie?: string;
  sujet: string;
  message: string;
}

export interface PublicContactResponse {
  reference: string;
  status: string;
  message: string;
}

export interface CmsContentBlock {
  id: number;
  sectionKey: string;
  locale: string;
  title: string;
  subtitle: string | null;
  body: string | null;
}

export interface CmsFaqItem {
  id: number;
  category: string;
  locale: string;
  question: string;
  answer: string;
  sortOrder: number;
}

export interface CmsMediaItem {
  id: number;
  category: 'AIRPORT' | 'DESTINATION';
  titleFr: string;
  titleEn: string;
  titleAr: string;
  captionFr: string | null;
  captionEn: string | null;
  captionAr: string | null;
  imageUrl: string;
  sourceAttribution: string;
}

export interface FlightFilters {
  direction?: 'DEPART' | 'ARRIVEE' | 'ALL';
  q?: string;
  compagnie?: string;
  statut?: string;
  date?: string;
}

@Injectable({ providedIn: 'root' })
export class PublicAirportService {
  private readonly http = inject(HttpClient);
  private readonly publicUrl = `${API_BASE_URL}/public`;

  getFlights(filters: FlightFilters = {}, silent = false): Observable<PublicVol[]> {
    let params = new HttpParams();
    if (filters.direction && filters.direction !== 'ALL') {
      params = params.set('direction', filters.direction);
    }
    if (filters.q?.trim()) {
      params = params.set('q', filters.q.trim());
    }
    if (filters.compagnie?.trim()) {
      params = params.set('compagnie', filters.compagnie.trim());
    }
    if (filters.statut?.trim()) {
      params = params.set('statut', filters.statut.trim());
    }
    if (filters.date?.trim()) {
      params = params.set('date', filters.date.trim());
    }
    return this.http.get<PublicVol[]>(`${this.publicUrl}/vols`, {
      params,
      context: silent ? new HttpContext().set(SKIP_ERROR_TOAST, true) : undefined,
    });
  }

  getFlight(id: number): Observable<PublicVol> {
    return this.http.get<PublicVol>(`${this.publicUrl}/vols/${id}`);
  }

  getAirlines(silent = false): Observable<PublicCompagnie[]> {
    return this.http.get<PublicCompagnie[]>(`${this.publicUrl}/compagnies`, {
      context: silent ? new HttpContext().set(SKIP_ERROR_TOAST, true) : undefined,
    });
  }

  getActiveAnnouncements(silent = false): Observable<PublicAnnonce[]> {
    return this.http.get<PublicAnnonce[]>(`${API_BASE_URL}/communication/annonces/actives`, {
      context: silent ? new HttpContext().set(SKIP_ERROR_TOAST, true) : undefined,
    });
  }

  getFlightSeats(volId: number): Observable<Siege[]> {
    return this.http.get<Siege[]>(`${API_BASE_URL}/vols/${volId}/sieges`);
  }

  createGuestBooking(payload: GuestBookingPayload): Observable<GuestBookingConfirmation> {
    return this.http.post<GuestBookingConfirmation>(`${this.publicUrl}/bookings`, payload);
  }

  findMyBooking(reference: string, email: string): Observable<EspacePassager> {
    return this.http.post<EspacePassager>(`${API_BASE_URL}/espace-passager/recherche`, {
      reference: reference.trim().toUpperCase(),
      email: email.trim().toLowerCase(),
    });
  }

  submitContact(payload: PublicContactPayload): Observable<PublicContactResponse> {
    return this.http.post<PublicContactResponse>(`${this.publicUrl}/contact`, payload);
  }

  getCmsBlocks(locale: string, silent = true): Observable<CmsContentBlock[]> {
    return this.http.get<CmsContentBlock[]>(`${this.publicUrl}/cms/blocks`, {
      params: new HttpParams().set('locale', locale),
      context: silent ? new HttpContext().set(SKIP_ERROR_TOAST, true) : undefined,
    });
  }

  getCmsFaqs(locale: string, silent = true): Observable<CmsFaqItem[]> {
    return this.http.get<CmsFaqItem[]>(`${this.publicUrl}/cms/faqs`, {
      params: new HttpParams().set('locale', locale),
      context: silent ? new HttpContext().set(SKIP_ERROR_TOAST, true) : undefined,
    });
  }

  getCmsGallery(silent = true): Observable<CmsMediaItem[]> {
    return this.http.get<CmsMediaItem[]>(`${this.publicUrl}/cms/gallery`, {
      context: silent ? new HttpContext().set(SKIP_ERROR_TOAST, true) : undefined,
    });
  }
}

export function flightStatusClass(statut: string): string {
  switch (statut) {
    case 'PROGRAMME':
      return 'on-time';
    case 'EMBARQUEMENT':
      return 'boarding';
    case 'RETARDE':
      return 'delayed';
    case 'ANNULE':
      return 'cancelled';
    default:
      return 'neutral';
  }
}
