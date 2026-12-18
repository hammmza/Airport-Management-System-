# Frontend ↔ Backend API Mapping — DJE Airport

This document maps every public and staff frontend feature to verified backend endpoints.

---

## 1. Public Airport Website APIs (No Login Required)

| Frontend Feature | Route | Backend Endpoint | Method | Notes |
|---|---|---|---|---|
| Health / API status | Header/Footer | `/api/health` | `GET` | Existing (`HealthController`) |
| Homepage & Flight Board | `/`, `/flights` | `/api/public/vols` | `GET` | New public read-only endpoint enriching `Vol` with airline, terminal, gate (from `AffectationPorteVol`), direction (`DEPART`/`ARRIVEE` relative to `DJE`) |
| Flight Details | `/flights/:id` | `/api/public/vols/{id}` (fallback `/api/vols/{id}`) | `GET` | Enriched flight details + available seat count |
| Seat Map (Guest Booking) | `/booking` | `/api/vols/{volId}/sieges` | `GET` | Existing (`SiegeController`) — returns seat number, class, occupied status |
| Airlines Directory | `/airlines` | `/api/public/compagnies` | `GET` | New public read-only endpoint exposing `Compagnie` (IATA, ICAO, name, country) |
| Active Announcements | `/`, `/announcements` | `/api/communication/annonces/actives` | `GET` | Existing (`AnnonceController`, `permitAll`) |
| Guest Booking Submit | `/booking` | `/api/public/bookings` | `POST` | New transactional endpoint: finds/creates `Passager` by email/passport, creates `Reservation`, optional seat pre-selection, simulated DEMO `Paiement`, issues `Billet` |
| Manage Booking | `/my-booking` | `/api/espace-passager/recherche` | `POST` | Existing (`EspacePassagerController`), rate-limited |
| Public Assistance / Contact | `/services/assistance`, `/contact` | `/api/public/contact` | `POST` | New rate-limited public inquiry/assistance endpoint (or mapped safely without exposing internal lists) |

---

## 2. Staff Authentication & Account

| Frontend Feature | Route | Backend Endpoint | Method |
|---|---|---|---|
| Staff Login | `/connexion` | `/api/auth/login` | `POST` |
| Current User / Change Password | `/mon-compte` | `/api/auth/me`, `/api/auth/mot-de-passe` | `GET`, `PUT` |
| My Notifications | `/notifications` | `/api/communication/mes-notifications/**` | `GET`, `PUT` |

---

## 3. Staff Portal Modules (Protected by JWT + Permissions)

| Module | Frontend Base Route | Backend Base Prefix | Required Permission(s) |
|---|---|---|---|
| Staff Overview Dashboard | `/staff` | `/api/operations/tableau-de-bord`, `/api/vols`, `/api/communication/annonces/actives` | Authenticated staff |
| Operations & Flights | `/operations/*` | `/api/operations/**` | `VOLS_LIRE` / `VOLS_GERER` |
| Passengers, Reservations, Tickets | `/passengers/*` | `/api/passagers/**`, `/api/reservations/**`, `/api/billets/**` | Authenticated staff (hardened in `SecurityConfig`) |
| Baggage, Checkpoints, Boarding | `/passengers/bagages`, `embarquement`, `points-controle` | `/api/bagages/**`, `/api/enregistrements/**`, `/api/points-controle/**`, `/api/vols/*/embarquement` | Authenticated staff |
| Customer Relations | `/passengers/assistances`, `reclamations`, `objets-trouves`, `avis` | `/api/assistances/**`, `/api/reclamations/**`, `/api/objets-trouves/**`, `/api/avis/**` | Authenticated staff |
| Parking & Transport | `/parking/*` | `/api/parking/**`, `/api/transports/**`, `/api/location/**` | `PARKING_LIRE` / `PARKING_GERER` |
| Commercial Billing | `/facturation/*` | `/api/facturation/**` | `FACTURATION_LIRE` / `FACTURATION_GERER` |
| Inventory & Procurement | `/stocks/*` | `/api/stocks/**` | `STOCKS_LIRE` / `STOCKS_GERER` |
| Cargo & Freight | `/fret/*` | `/api/fret/**` | `FRET_LIRE` / `FRET_GERER` |
| Communication | `/communication/*` | `/api/communication/**` | `COMMUNICATION_GERER` |
| Maintenance & Incidents | `/maintenance/*`, `/incidents/*`, `/signalement` | `/api/maintenance/**`, `/api/incidents/**` | `MAINTENANCE_*`, `INCIDENTS_*` |
| HR, Users, Roles, Audit Log | `/rh/*`, `/admin/*`, `/journal/*` | `/api/rh/**`, `/api/admin/**`, `/api/admin/journal/**` | `RH_*`, `UTILISATEURS_GERER`, `JOURNAL_LIRE` |
