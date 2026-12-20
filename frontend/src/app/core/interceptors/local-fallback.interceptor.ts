import {
  HttpErrorResponse,
  HttpInterceptorFn,
  HttpResponse,
} from '@angular/common/http';
import { catchError, of, throwError } from 'rxjs';
import { isDevMode } from '@angular/core';

import { LoginResponse, Permission } from '../auth/auth.model';

interface LocalFlight {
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
  terminal: string;
  porte: string;
  direction: 'DEPART' | 'ARRIVEE';
}

const LOCAL_AIRLINES = [
  { id: 1, codeIata: 'TU', codeOaci: 'TAR', nom: 'Tunisair', pays: 'Tunisie' },
  { id: 2, codeIata: 'UG', codeOaci: 'TUX', nom: 'Tunisair Express', pays: 'Tunisie' },
  { id: 3, codeIata: 'BJ', codeOaci: 'LBT', nom: 'Nouvelair', pays: 'Tunisie' },
  { id: 4, codeIata: 'TO', codeOaci: 'TVF', nom: 'Transavia France', pays: 'France' },
  { id: 5, codeIata: 'X3', codeOaci: 'TUI', nom: 'TUIfly', pays: 'Allemagne' },
  { id: 6, codeIata: 'NO', codeOaci: 'NOS', nom: 'Neos', pays: 'Italie' },
];

function isoOffset(daysOffset: number, hour: number, minute = 0): string {
  const d = new Date();
  d.setDate(d.getDate() + daysOffset);
  d.setHours(hour, minute, 0, 0);
  const pad = (n: number) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}:00`;
}

const LOCAL_FLIGHTS: LocalFlight[] = [
  {
    id: 1,
    numeroVol: 'TU712',
    compagnieCode: 'TU',
    compagnieNom: 'Tunisair',
    aeroportDepart: 'DJE',
    aeroportArrivee: 'CDG',
    dateHeureDepart: isoOffset(0, 10, 30),
    dateHeureArrivee: isoOffset(0, 13, 25),
    capacite: 162,
    statut: 'EMBARQUEMENT',
    terminal: 'T1',
    porte: 'A04',
    direction: 'DEPART',
  },
  {
    id: 2,
    numeroVol: 'BJ520',
    compagnieCode: 'BJ',
    compagnieNom: 'Nouvelair',
    aeroportDepart: 'DJE',
    aeroportArrivee: 'LYS',
    dateHeureDepart: isoOffset(0, 12, 15),
    dateHeureArrivee: isoOffset(0, 14, 55),
    capacite: 180,
    statut: 'PROGRAMME',
    terminal: 'T1',
    porte: 'A07',
    direction: 'DEPART',
  },
  {
    id: 3,
    numeroVol: 'TO3185',
    compagnieCode: 'TO',
    compagnieNom: 'Transavia France',
    aeroportDepart: 'ORY',
    aeroportArrivee: 'DJE',
    dateHeureDepart: isoOffset(0, 9, 45),
    dateHeureArrivee: isoOffset(0, 12, 30),
    capacite: 189,
    statut: 'PROGRAMME',
    terminal: 'T1',
    porte: 'B02',
    direction: 'ARRIVEE',
  },
  {
    id: 4,
    numeroVol: 'UG104',
    compagnieCode: 'UG',
    compagnieNom: 'Tunisair Express',
    aeroportDepart: 'DJE',
    aeroportArrivee: 'TUN',
    dateHeureDepart: isoOffset(0, 14, 40),
    dateHeureArrivee: isoOffset(0, 15, 45),
    capacite: 72,
    statut: 'RETARDE',
    terminal: 'T1',
    porte: 'A02',
    direction: 'DEPART',
  },
  {
    id: 5,
    numeroVol: 'X34812',
    compagnieCode: 'X3',
    compagnieNom: 'TUIfly',
    aeroportDepart: 'FRA',
    aeroportArrivee: 'DJE',
    dateHeureDepart: isoOffset(0, 13, 10),
    dateHeureArrivee: isoOffset(0, 16, 0),
    capacite: 189,
    statut: 'PROGRAMME',
    terminal: 'T1',
    porte: 'B05',
    direction: 'ARRIVEE',
  },
  {
    id: 6,
    numeroVol: 'NO2410',
    compagnieCode: 'NO',
    compagnieNom: 'Neos',
    aeroportDepart: 'FCO',
    aeroportArrivee: 'DJE',
    dateHeureDepart: isoOffset(1, 11, 20),
    dateHeureArrivee: isoOffset(1, 13, 0),
    capacite: 186,
    statut: 'PROGRAMME',
    terminal: 'T1',
    porte: 'B03',
    direction: 'ARRIVEE',
  },
  {
    id: 7,
    numeroVol: 'TU634',
    compagnieCode: 'TU',
    compagnieNom: 'Tunisair',
    aeroportDepart: 'DJE',
    aeroportArrivee: 'MRS',
    dateHeureDepart: isoOffset(1, 15, 30),
    dateHeureArrivee: isoOffset(1, 17, 45),
    capacite: 162,
    statut: 'PROGRAMME',
    terminal: 'T1',
    porte: 'A06',
    direction: 'DEPART',
  },
  {
    id: 8,
    numeroVol: 'BJ218',
    compagnieCode: 'BJ',
    compagnieNom: 'Nouvelair',
    aeroportDepart: 'DJE',
    aeroportArrivee: 'BRU',
    dateHeureDepart: isoOffset(2, 8, 50),
    dateHeureArrivee: isoOffset(2, 11, 55),
    capacite: 180,
    statut: 'PROGRAMME',
    terminal: 'T1',
    porte: 'A05',
    direction: 'DEPART',
  },
];

const LOCAL_ANNOUNCEMENTS = [
  {
    id: 1,
    titre: 'Enregistrement recommandé 2h avant le départ',
    contenu:
      'Les comptoirs d’enregistrement du terminal unique de Djerba–Zarzis ferment 45 minutes avant l’heure prévue de décollage.',
    type: 'INFO',
    priorite: 1,
    dateDebut: isoOffset(-1, 8, 0),
    dateFin: null,
  },
  {
    id: 2,
    titre: 'Accès Parking & Dépose-minute Terminal',
    contenu:
      'Les parcs de stationnement face à l’aérogare et la station de taxis officiels devant les Arrivées sont ouverts 24h/24.',
    type: 'OPERATIONNEL',
    priorite: 2,
    dateDebut: isoOffset(-2, 9, 0),
    dateFin: null,
  },
];

interface StoredBooking {
  reference: string;
  email: string;
  nomPassager: string;
  flight: LocalFlight;
  classe: string;
  montant: number;
  numeroBillet: string;
  siege: string | null;
}

const LOCAL_PASSENGERS = [
  { id: 1, nom: 'Ben Ali', prenom: 'Yasmine', email: 'yasmine.benali@passenger.tn', telephone: '+216 20 123 456', nationalite: 'Tunisienne', numeroPasseport: 'TN482910' },
  { id: 2, nom: 'Trabelsi', prenom: 'Karim', email: 'karim.trabelsi@passenger.tn', telephone: '+216 55 310 220', nationalite: 'Tunisienne', numeroPasseport: 'TN771204' },
  { id: 3, nom: 'Laurent', prenom: 'Claire', email: 'claire.laurent@passenger.tn', telephone: '+33 6 12 44 89 10', nationalite: 'Française', numeroPasseport: 'FR991820' },
];

const LOCAL_BOOKINGS: StoredBooking[] = [
  {
    reference: 'DJE101',
    email: 'yasmine.benali@passenger.tn',
    nomPassager: 'Yasmine Ben Ali',
    flight: LOCAL_FLIGHTS[0],
    classe: 'ECONOMIQUE',
    montant: 350,
    numeroBillet: 'TKT1000248910',
    siege: '12A',
  },
];

const ALL_STAFF_PERMISSIONS: Permission[] = [
  'UTILISATEURS_GERER',
  'JOURNAL_LIRE',
  'VOLS_LIRE',
  'VOLS_GERER',
  'RH_LIRE',
  'RH_GERER',
  'INCIDENTS_LIRE',
  'INCIDENTS_DECLARER',
  'INCIDENTS_GERER',
  'PASSAGERS_GERER',
  'PARKING_LIRE',
  'PARKING_GERER',
  'FACTURATION_LIRE',
  'FACTURATION_GERER',
  'STOCKS_LIRE',
  'STOCKS_GERER',
  'FRET_LIRE',
  'FRET_GERER',
  'COMMUNICATION_GERER',
  'MAINTENANCE_LIRE',
  'MAINTENANCE_GERER',
  'CMS_GERER',
];

function ok<T>(body: T, status = 200) {
  return of(new HttpResponse({ status, body }));
}

export const localFallbackInterceptor: HttpInterceptorFn = (req, next) => {
  // Production always relies on the real API.
  if (!isDevMode()) return next(req);
  return next(req).pipe(
    catchError((err: unknown) => {
      const isNetworkOrWrongServer =
        err instanceof HttpErrorResponse &&
        (err.status === 0 || (err.status === 404 && !err.error?.timestamp));
      if (!isNetworkOrWrongServer) {
        return throwError(() => err);
      }

      const url = new URL(req.urlWithParams, 'http://localhost');
      const path = url.pathname;

      if (path === '/api/health') {
        return ok({ status: 'UP', database: 'LOCAL_CACHE' });
      }

      if (path === '/api/auth/login' && req.method === 'POST') {
        const body = req.body as { email?: string; motDePasse?: string } | null;
        const email = (body?.email ?? '').trim().toLowerCase();
        const pass = body?.motDePasse ?? '';
        if (!email || pass.length < 6) {
          return throwError(
            () =>
              new HttpErrorResponse({
                status: 401,
                error: { message: 'Email ou mot de passe invalide (min. 6 caractères).' },
              }),
          );
        }

        const isPassenger = email.endsWith('@passenger.tn');
        const expireLe = new Date(Date.now() + 8 * 3600 * 1000).toISOString();
        const res: LoginResponse = {
          token: 'local-session-token',
          expireLe,
          utilisateur: {
            id: isPassenger ? 101 : 1,
            email,
            nom: isPassenger ? 'Ben Ali' : 'Admin',
            prenom: isPassenger ? 'Yasmine' : 'DJE',
            roles: isPassenger ? ['PASSENGER'] : ['ADMIN', 'SUPER_ADMIN'],
            permissions: isPassenger ? ['PASSENGER_PORTAL'] : ALL_STAFF_PERMISSIONS,
          },
        };
        return ok(res);
      }

      if (path === '/api/public/vols' && req.method === 'GET') {
        const dir = url.searchParams.get('direction')?.toUpperCase() ?? '';
        const q = url.searchParams.get('q')?.trim().toUpperCase() ?? '';
        const comp = url.searchParams.get('compagnie')?.trim().toUpperCase() ?? '';
        const stat = url.searchParams.get('statut')?.trim().toUpperCase() ?? '';
        const date = url.searchParams.get('date')?.trim() ?? '';

        const filtered = LOCAL_FLIGHTS.filter((f) => {
          if (dir && dir !== 'ALL' && f.direction !== dir) return false;
          if (comp && f.compagnieCode !== comp) return false;
          if (stat && f.statut !== stat) return false;
          if (date && !f.dateHeureDepart.startsWith(date)) return false;
          if (
            q &&
            !f.numeroVol.toUpperCase().includes(q) &&
            !f.compagnieNom.toUpperCase().includes(q) &&
            !f.aeroportDepart.toUpperCase().includes(q) &&
            !f.aeroportArrivee.toUpperCase().includes(q)
          ) {
            return false;
          }
          return true;
        });
        return ok(filtered);
      }

      const flightMatch = path.match(/^\/api\/(?:public\/)?vols\/(\d+)$/);
      if (flightMatch && req.method === 'GET') {
        const id = Number(flightMatch[1]);
        const found = LOCAL_FLIGHTS.find((f) => f.id === id) ?? LOCAL_FLIGHTS[0];
        return ok(found);
      }

      const seatsMatch = path.match(/^\/api\/vols\/(\d+)\/sieges$/);
      if (seatsMatch && req.method === 'GET') {
        const seats = [];
        const cols = ['A', 'B', 'C', 'D'];
        let id = 1;
        for (let row = 1; row <= 6; row++) {
          for (const col of cols) {
            seats.push({
              id: id++,
              numero: `${row}${col}`,
              classe: row <= 2 ? 'AFFAIRES' : 'ECONOMIQUE',
              occupe: (row + col.charCodeAt(0)) % 5 === 0,
            });
          }
        }
        return ok(seats);
      }

      if (path === '/api/public/compagnies' && req.method === 'GET') {
        return ok(LOCAL_AIRLINES);
      }

      if (path === '/api/communication/annonces/actives' && req.method === 'GET') {
        return ok(LOCAL_ANNOUNCEMENTS);
      }

      if (path === '/api/public/bookings' && req.method === 'POST') {
        const b = req.body as {
          volId: number;
          classe: string;
          siegeId?: number | null;
          nom: string;
          prenom: string;
          email: string;
          telephone?: string;
          nationalite?: string;
          numeroPasseport?: string;
        };
        const flight = LOCAL_FLIGHTS.find((f) => f.id === b.volId) ?? LOCAL_FLIGHTS[0];
        const ref = 'DJE' + Math.floor(100 + Math.random() * 899);
        const ticket = 'TKT' + Math.floor(1000000000 + Math.random() * 8999999999);
        const montant = b.classe === 'AFFAIRES' ? 950 : 350;
        const nomPassager = `${b.prenom} ${b.nom}`;
        let seatLabel = '14C';
        if (b.siegeId && b.siegeId > 0) {
          const cols = ['A', 'B', 'C', 'D'];
          const row = Math.floor((b.siegeId - 1) / 4) + 1;
          const col = cols[(b.siegeId - 1) % 4];
          seatLabel = `${row}${col}`;
        }
        const emailLower = b.email.trim().toLowerCase();
        if (!LOCAL_PASSENGERS.some((p) => p.email.toLowerCase() === emailLower)) {
          LOCAL_PASSENGERS.unshift({
            id: LOCAL_PASSENGERS.length + 1,
            nom: b.nom.trim(),
            prenom: b.prenom.trim(),
            email: emailLower,
            telephone: b.telephone ?? '',
            nationalite: b.nationalite ?? 'Tunisienne',
            numeroPasseport: b.numeroPasseport ?? '',
          });
        }
        LOCAL_BOOKINGS.unshift({
          reference: ref,
          email: emailLower,
          nomPassager,
          flight,
          classe: b.classe,
          montant,
          numeroBillet: ticket,
          siege: seatLabel,
        });
        return ok(
          {
            reference: ref,
            numeroBillet: ticket,
            nomPassager,
            numeroVol: flight.numeroVol,
            compagnieNom: flight.compagnieNom,
            aeroportDepart: flight.aeroportDepart,
            aeroportArrivee: flight.aeroportArrivee,
            dateHeureDepart: flight.dateHeureDepart,
            classe: b.classe,
            montant,
            statutReservation: 'CONFIRMEE',
            siege: seatLabel,
            confirmee: true,
          },
          201,
        );
      }

      if (path === '/api/espace-passager/recherche' && req.method === 'POST') {
        const b = req.body as { reference?: string; email?: string };
        const ref = (b?.reference ?? '').trim().toUpperCase();
        const email = (b?.email ?? '').trim().toLowerCase();
        const found = LOCAL_BOOKINGS.find(
          (item) => item.reference === ref && item.email === email,
        );
        if (!found) {
          return throwError(
            () =>
              new HttpErrorResponse({
                status: 404,
                error: { message: 'Aucune réservation trouvée.' },
              }),
          );
        }
        return ok({
          voyage: {
            reservation: {
              id: 1,
              reference: found.reference,
              passagerId: 1,
              passagerNom: found.nomPassager,
              volId: found.flight.id,
              numeroVol: found.flight.numeroVol,
              compagnieNom: found.flight.compagnieNom,
              aeroportDepart: found.flight.aeroportDepart,
              aeroportArrivee: found.flight.aeroportArrivee,
              dateHeureDepart: found.flight.dateHeureDepart,
              classe: found.classe,
              montant: found.montant,
              statut: 'CONFIRMEE',
              dateReservation: isoOffset(-1, 10, 0),
              dateAnnulation: null,
            },
            paiements: [],
            billet: {
              id: 1,
              numeroBillet: found.numeroBillet,
              reservationId: 1,
              statut: 'EMIS',
              dateEmission: isoOffset(-1, 10, 5),
              siegeId: 1,
              siegeNumero: found.siege,
              enregistrementId: null,
              canalEnregistrement: null,
              dateEnregistrement: null,
            },
            bagages: [],
            assistances: [],
            avis: null,
          },
          reclamations: [],
        });
      }

      if (path === '/api/public/contact' && req.method === 'POST') {
        return ok(
          {
            reference: 'DJE-MSG101',
            status: 'RECEIVED',
            message: 'Votre demande a bien été enregistrée.',
          },
          201,
        );
      }

      if (path === '/api/analytics/overview' && req.method === 'GET') {
        return ok({
          days: Number(url.searchParams.get('days') ?? 30),
          totalFlights: LOCAL_FLIGHTS.length,
          flightsDeltaPct: 12.5,
          departures: LOCAL_FLIGHTS.filter((f) => f.direction === 'DEPART').length,
          arrivals: LOCAL_FLIGHTS.filter((f) => f.direction === 'ARRIVEE').length,
          delayedFlights: LOCAL_FLIGHTS.filter((f) => f.statut === 'RETARDE').length,
          cancelledFlights: 0,
          onTimeRatePct: 87.5,
          totalPassengers: 642,
          totalReservations: LOCAL_BOOKINGS.length + 124,
          confirmedReservations: LOCAL_BOOKINGS.length + 118,
          avgOccupancyPct: 78.4,
          checkedInCount: 96,
          totalBaggage: 142,
          lostBaggage: 1,
          assistanceCount: 8,
          complaintsCount: 3,
          dailyFlights: [
            { date: isoOffset(-2, 0).slice(0, 10), departures: 3, arrivals: 3, delayed: 0, cancelled: 0 },
            { date: isoOffset(-1, 0).slice(0, 10), departures: 4, arrivals: 3, delayed: 1, cancelled: 0 },
            { date: isoOffset(0, 0).slice(0, 10), departures: 3, arrivals: 2, delayed: 1, cancelled: 0 },
          ],
          statusDistribution: [
            { label: 'PROGRAMME', count: 6 },
            { label: 'EMBARQUEMENT', count: 1 },
            { label: 'RETARDE', count: 1 },
          ],
          airlinePerformance: LOCAL_AIRLINES.map((a, idx) => ({
            codeIata: a.codeIata,
            nom: a.nom,
            flights: 2 + (idx % 3),
            delayed: idx === 1 ? 1 : 0,
            passengers: 45 + idx * 18,
            occupancyPct: 74 + idx * 3,
          })),
          topRoutes: [
            { route: 'DJE → CDG', flights: 14 },
            { route: 'DJE → TUN', flights: 12 },
            { route: 'ORY → DJE', flights: 10 },
            { route: 'DJE → LYS', flights: 8 },
          ],
          baggageBreakdown: [{ label: 'CHARGE', count: 92 }, { label: 'LIVRE', count: 49 }],
          hourlyDemand: [
            { hour: '06:00', arrivals: 3, departures: 4 },
            { hour: '08:00', arrivals: 5, departures: 7 },
            { hour: '10:00', arrivals: 8, departures: 10 },
            { hour: '12:00', arrivals: 7, departures: 8 },
            { hour: '14:00', arrivals: 5, departures: 6 },
            { hour: '16:00', arrivals: 9, departures: 8 },
            { hour: '18:00', arrivals: 6, departures: 5 },
            { hour: '20:00', arrivals: 4, departures: 3 },
          ],
          turnarounds: LOCAL_FLIGHTS.map((f, idx) => {
            const boarded = Math.round(f.capacite * (0.76 + (idx % 3) * 0.06));
            const remaining = Math.max(0, f.capacite - boarded);
            const pct = Math.round((boarded / f.capacite) * 100);
            return {
              flight: f.numeroVol,
              airlineCode: f.compagnieCode,
              scheduledTime: f.dateHeureDepart.slice(11, 16),
              estimatedTime: f.statut === 'RETARDE' ? '15:15' : f.dateHeureDepart.slice(11, 16),
              route: `${f.aeroportDepart} → ${f.aeroportArrivee}`,
              aircraftType: idx % 2 === 0 ? 'A320' : 'B738',
              registration: idx % 2 === 0 ? `TS-IM${String.fromCharCode(65 + idx)}` : `F-HTV${idx}`,
              status: f.statut,
              terminal: f.terminal,
              stand: `10${idx + 1}`,
              gate: f.porte,
              paxBoarded: boarded,
              paxRemaining: remaining,
              paxPct: pct,
            };
          }),
        });
      }

      if (path === '/api/passagers' && req.method === 'GET') {
        return ok(LOCAL_PASSENGERS);
      }

      if (path === '/api/reservations' && req.method === 'GET') {
        return ok(
          LOCAL_BOOKINGS.map((b, i) => ({
            id: i + 1,
            reference: b.reference,
            passagerId: i + 1,
            passagerNom: b.nomPassager,
            volId: b.flight.id,
            numeroVol: b.flight.numeroVol,
            compagnieNom: b.flight.compagnieNom,
            aeroportDepart: b.flight.aeroportDepart,
            aeroportArrivee: b.flight.aeroportArrivee,
            dateHeureDepart: b.flight.dateHeureDepart,
            classe: b.classe,
            montant: b.montant,
            statut: 'CONFIRMEE',
            dateReservation: isoOffset(-1, 10, 0),
            dateAnnulation: null,
          })),
        );
      }

      if (path === '/api/operations/tableau-de-bord' && req.method === 'GET') {
        return ok([
          { libelle: 'Vols du jour', valeur: String(LOCAL_FLIGHTS.length), detail: 'Départs & Arrivées DJE' },
          { libelle: 'Enregistrement ouvert', valeur: '3', detail: 'Terminal 1' },
          { libelle: 'Retards actifs', valeur: '1', detail: 'UG104' },
        ]);
      }

      if (path === '/api/operations/vols' && req.method === 'GET') {
        return ok(LOCAL_FLIGHTS);
      }

      if (path === '/api/passenger-portal/overview' && req.method === 'GET') {
        const b = LOCAL_BOOKINGS[0];
        return ok({
          passager: {
            id: 1,
            nom: 'Ben Ali',
            prenom: 'Yasmine',
            email: b.email,
            telephone: '+216 20 123 456',
            nationalite: 'Tunisienne',
          },
          upcomingCount: LOCAL_BOOKINGS.length,
          pastCount: 1,
          baggageCount: 1,
          nextTrip: {
            reservation: {
              id: 1,
              reference: b.reference,
              passagerId: 1,
              passagerNom: b.nomPassager,
              volId: b.flight.id,
              numeroVol: b.flight.numeroVol,
              compagnieNom: b.flight.compagnieNom,
              aeroportDepart: b.flight.aeroportDepart,
              aeroportArrivee: b.flight.aeroportArrivee,
              dateHeureDepart: b.flight.dateHeureDepart,
              classe: b.classe,
              montant: b.montant,
              statut: 'CONFIRMEE',
              dateReservation: isoOffset(-1, 10, 0),
              dateAnnulation: null,
            },
            paiements: [],
            billet: {
              id: 1,
              numeroBillet: b.numeroBillet,
              reservationId: 1,
              statut: 'EMIS',
              dateEmission: isoOffset(-1, 10, 5),
              siegeId: 1,
              siegeNumero: b.siege,
              enregistrementId: null,
              canalEnregistrement: null,
              dateEnregistrement: null,
            },
            bagages: [],
            assistances: [],
            avis: null,
          },
          upcoming: LOCAL_BOOKINGS.map((x, idx) => ({
            id: idx + 1,
            reference: x.reference,
            passagerId: 1,
            passagerNom: x.nomPassager,
            volId: x.flight.id,
            numeroVol: x.flight.numeroVol,
            compagnieNom: x.flight.compagnieNom,
            aeroportDepart: x.flight.aeroportDepart,
            aeroportArrivee: x.flight.aeroportArrivee,
            dateHeureDepart: x.flight.dateHeureDepart,
            classe: x.classe,
            montant: x.montant,
            statut: 'CONFIRMEE',
            dateReservation: isoOffset(-1, 10, 0),
            dateAnnulation: null,
          })),
          past: [],
        });
      }

      if (path === '/api/passenger-portal/bagages') {
        return ok([
          {
            id: 1,
            enregistrementId: 1,
            numeroEtiquette: 'TU482913',
            type: 'SOUTE',
            poidsKg: 18.5,
            statut: 'ENREGISTRE',
            dateEnregistrement: isoOffset(0, 8, 15),
          },
        ]);
      }

      if (path === '/api/passenger-portal/reclamations') {
        return ok([]);
      }

      if (path === '/api/cms/blocks') {
        return ok([
          {
            id: 1,
            sectionKey: 'HERO',
            locale: 'fr',
            title: 'Votre porte d’entrée vers Djerba.',
            subtitle: 'Aéroport International de Djerba–Zarzis (DJE / DTTJ)',
            body: 'Plateforme numérique de gestion de l’aéroport Djerba–Zarzis.',
          },
        ]);
      }

      if (path === '/api/cms/faqs' || path === '/api/cms/gallery') {
        return ok([]);
      }

      if (path === '/api/vols' && req.method === 'GET') {
        return ok(LOCAL_FLIGHTS);
      }

      if (path === '/api/bagages' && req.method === 'GET') {
        return ok([
          { id: 1, enregistrementId: 1, numeroEtiquette: 'TU482913', type: 'SOUTE', poidsKg: 18.5, statut: 'CHARGE', dateEnregistrement: isoOffset(0, 8, 15) },
          { id: 2, enregistrementId: 2, numeroEtiquette: 'BJ109234', type: 'SOUTE', poidsKg: 21.0, statut: 'ENREGISTRE', dateEnregistrement: isoOffset(0, 9, 20) },
          { id: 3, enregistrementId: 3, numeroEtiquette: 'TO774120', type: 'CABINE', poidsKg: 8.5, statut: 'LIVRE', dateEnregistrement: isoOffset(-1, 14, 10) },
        ]);
      }

      if (path === '/api/reclamations' && req.method === 'GET') {
        return ok([
          { id: 1, reference: 'REC-1042', passagerId: 1, passagerNom: 'Yasmine Ben Ali', categorie: 'BAGAGE', sujet: 'Poignée endommagée', description: 'Valise soute arrivée avec poignée cassée.', statut: 'EN_COURS', dateCreation: isoOffset(-1, 16, 0) },
          { id: 2, reference: 'REC-1043', passagerId: 2, passagerNom: 'Karim Trabelsi', categorie: 'VOL', sujet: 'Retard UG104', description: 'Information sur le nouvel horaire d’embarquement.', statut: 'OUVERTE', dateCreation: isoOffset(0, 10, 15) },
        ]);
      }

      if (path === '/api/assistances' && req.method === 'GET') {
        return ok([
          { id: 1, reservationId: 1, passagerNom: 'Claire Laurent', type: 'FAUTEUIL_ROULANT', statut: 'PLANIFIEE', commentaire: 'Accompagnement porte A04', dateDemande: isoOffset(0, 7, 30) },
        ]);
      }

      if (path === '/api/points-controle' && req.method === 'GET') {
        return ok([
          { id: 1, code: 'PIF-T1-A', nom: 'Contrôle Sûreté Terminal 1 — Zone A', type: 'PIF', actif: true },
          { id: 2, code: 'PAF-T1-D', nom: 'Contrôle Passeports Départs', type: 'PAF', actif: true },
        ]);
      }

      if (path === '/api/objets-trouves' && req.method === 'GET') {
        return ok([
          { id: 1, reference: 'OBJ-2026-01', categorie: 'ELECTRONIQUE', description: 'Tablette tactile noire retrouvée en salle d’embarquement', lieu: 'Porte A04', statut: 'CONSERVE', dateDecouverte: isoOffset(-2, 11, 0) },
        ]);
      }

      if (path === '/api/avis' && req.method === 'GET') {
        return ok([
          { id: 1, passagerNom: 'Yasmine Ben Ali', note: 5, commentaire: 'Passage fluide au contrôle et personnel accueillant à DJE.', dateAvis: isoOffset(-1, 19, 0) },
        ]);
      }

      if (path.startsWith('/api/communication/mes-notifications') && req.method === 'GET') {
        return ok([]);
      }

      if (
        req.method === 'GET' &&
        (path.startsWith('/api/operations/') ||
          path.startsWith('/api/parking/') ||
          path.startsWith('/api/transports/') ||
          path.startsWith('/api/location/') ||
          path.startsWith('/api/facturation/') ||
          path.startsWith('/api/stocks/') ||
          path.startsWith('/api/fret/') ||
          path.startsWith('/api/communication/') ||
          path.startsWith('/api/rh/') ||
          path.startsWith('/api/maintenance/') ||
          path.startsWith('/api/incidents/') ||
          path.startsWith('/api/admin/'))
      ) {
        if (path.endsWith('/tableau-de-bord')) {
          return ok([
            { libelle: 'Cache Local', valeur: 'DISPONIBLE', detail: 'Backend hors-ligne (fallback)' },
          ]);
        }
        return ok([]);
      }

      return throwError(() => err);
    }),
  );
};
