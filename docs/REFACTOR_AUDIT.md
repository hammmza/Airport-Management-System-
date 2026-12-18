# Technical Refactor Audit — DJE Airport Platform

**Repository:** `Airport-Management-System`  
**Branch:** `refonte/airport-public-admin`  
**Target Identity:** Djerba–Zarzis International Airport (`DJE` / `DTTJ`), *"Your Gateway to Djerba."* (conceptual digital platform, not claiming official OACA operation).

---

## 1. Current Architecture Summary

| Layer | Technology | Current State |
|---|---|---|
| Frontend | Angular `^21.2.0`, TypeScript `~5.9.2`, standalone components, lazy routes | Single sidebar admin shell (`core/layout/layout.html`), no public website, no i18n/RTL, French-only UI |
| Backend | Spring Boot `4.1.0`, Java `21`, Spring Data JPA, Spring Security (JWT HS256) | 11+ domain modules (`auth`, `operations`, `passengers`, `parking`, `facturation`, `stocks`, `fret`, `communication`, `rh`, `maintenance`, `admin`) |
| Database | PostgreSQL + Flyway (`V1`, `V2`, `V100`–`V120`) | `ddl-auto=validate`; migrations are versioned and must remain untouched |

---

## 2. Security & Boundary Audit

### Critical Findings in `SecurityConfig.java`
1. **Over-permissive fallback (`anyRequest().permitAll()`):**
   - `SecurityConfig.java` protects `/api/operations/**`, `/api/parking/**`, `/api/facturation/**`, `/api/stocks/**`, `/api/fret/**`, `/api/communication/**`, `/api/rh/**`, `/api/maintenance/**`, `/api/admin/**`, and `/api/incidents/**`.
   - However, because `anyRequest().permitAll()` is at the bottom, **all passenger-module endpoints** (`/api/passagers/**`, `/api/reservations/**`, `/api/billets/**`, `/api/bagages/**`, `/api/points-controle/**`, `/api/vols/*/embarquement`, `/api/assistances/**`, `/api/reclamations/**`, `/api/objets-trouves/**`, `/api/avis/**`) are currently **unauthenticated**.
   - **Risk:** Anyone can list all passengers (PII/passport numbers), list all reservations, check in/board passengers, or modify baggage/checkpoints without a JWT.
2. **Public vs. Staff Separation Plan:**
   - **Explicitly Public (`permitAll`):**
     - `GET /api/health`
     - `POST /api/auth/login`
     - `GET /api/communication/annonces/actives`
     - `GET /api/vols`, `GET /api/vols/{id}`, `GET /api/vols/{volId}/sieges` (read-only flight & seat availability)
     - New dedicated `GET /api/public/**` (flights board with terminal/gate/airline/filters, airlines directory, flight details)
     - New dedicated `POST /api/public/bookings` (transactional guest booking with rate limiting & duplicate protection)
     - `POST /api/espace-passager/recherche` (booking reference + email lookup, rate-limited, returns only authorized trip details)
     - `POST /api/public/assistance` / `POST /api/public/contact` (public passenger assistance / contact request submission)
   - **Staff-Only (authenticated + permissions):**
     - Lock down `/api/passagers/**`, `/api/reservations/**`, `/api/billets/**`, `/api/bagages/**`, `/api/enregistrements/**`, `/api/points-controle/**`, `/api/vols/*/embarquement`, `/api/assistances/**`, `/api/reclamations/**`, `/api/objets-trouves/**`, `/api/demandes-restitution/**`, `/api/avis/**` behind JWT authentication (using existing `PASSAGERS_LIRE` / `PASSAGERS_GERER` or `ROLE_ADMIN` / authenticated staff rules, verified against `V105`–`V120` permissions).
3. **Simulated Payment & Demo Rules:**
   - `ReservationService.payer()` implements simulated payment only (`StatutPaiement.ACCEPTEE` / `REFUSEE`). No real card details are stored or processed. All public booking UI must clearly label payment as **DEMO**.

---

## 3. Frontend Architecture Audit

1. **Routing & Shell (`app.routes.ts`):**
   - Currently `/` renders `Home` inside the single `Layout` (`app.html` wraps `<router-outlet>` inside `<app-layout>`).
   - **Refactor:** Move to layout-grouped routing:
     - **Public Layout (`PublicLayout`)**: `/`, `/flights`, `/flights/:id`, `/booking`, `/booking/confirmation`, `/my-booking`, `/airlines`, `/services`, `/services/parking`, `/services/transport`, `/services/baggage`, `/services/assistance`, `/travel-guide`, `/announcements`, `/contact`.
     - **Auth Route (standalone):** `/connexion` (and `/staff/login` alias).
     - **Staff Layout (`StaffLayout` — existing upgraded `Layout`)**: `/staff` (dashboard), `/operations/*`, `/passengers/*`, `/parking/*`, `/facturation/*`, `/stocks/*`, `/fret/*`, `/communication/*`, `/rh/*`, `/admin/*`, `/journal/*`, `/maintenance/*`, `/incidents/*`, `/signalement`, `/notifications`, `/mon-compte`.
2. **Design System & Typography:**
   - Replace generic dashboard styling with a dedicated **DJE Airport** design system:
     - Midnight Navy (`#0B1F3A`), Warm Ivory (`#FAF8F4`), Mediterranean Turquoise (`#0E8A9D`), Sand (`#E8DFD1`), and semantic status badges (green/amber/red).
     - High-legibility typography (`Plus Jakarta Sans` / `Inter` + `JetBrains Mono` for flight numbers, IATA codes, and board times, plus `Cairo` / `Noto Sans Arabic` for Arabic RTL).
3. **Multilingual & RTL:**
   - No i18n library is installed in `package.json`. Implement a lightweight, zero-dependency signal-based `I18nService` + `t` pipe supporting `fr` (default), `en`, and `ar` (automatically toggling `document.documentElement.dir = 'rtl'` and `lang`).

---

## 4. Database & Migration Constraints

- Existing Flyway migrations (`V1`–`V120`) must **never** be modified.
- Existing tables (`vol`, `compagnie`, `passager`, `reservation`, `paiement`, `billet`, `siege`, `affectation_porte_vol`, `terminal`, `porte`, `annonce`, etc.) already support all core entities.
- Any new endpoint must reuse existing entities/repositories without duplicating tables.
