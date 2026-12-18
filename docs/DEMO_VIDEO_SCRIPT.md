# Script de Vidéo de Démonstration — Airport Management System (DJE / DTTJ)

**Durée recommandée :** 2 min 30 – 3 min  
**Objectif :** Présenter le fonctionnement global de l’application et mettre en évidence les interactions **Frontend Angular 21 ↔ Backend Spring Boot 4.1 ↔ Base PostgreSQL (`airport_db`)**.

---

## Séquence 1 — Architecture & Démarrage (0:00 – 0:25)
- **À l’écran :** Terminal montrant `mvn spring-boot:run` (migrations Flyway `V1`–`V121` + `DemoDataSeeder` qui alimente `airport_db`) et `GET http://localhost:8080/api/health` → `{"status":"UP"}`.
- **Narration :** Présentation de l’architecture 3-tiers (Angular 21 → API REST JSON sécurisée par JWT → Spring Boot / JPA → PostgreSQL).

## Séquence 2 — Expérience Invité / Public (0:25 – 1:10)
- **À l’écran :**
  1. Page d’accueil `/` : recherche d’un vol (ex. `DJE → CDG`, `TU712`), tableau des départs/arrivées (`GET /api/public/vols`), compagnies (`GET /api/public/compagnies`).
  2. Réservation sans compte (`/booking`) : choix du vol, saisie passager, choix du siège (`GET /api/vols/{id}/sieges`), confirmation démo (`POST /api/public/bookings`) qui crée transactionnellement le passager, la réservation, le paiement simulé et le billet en base PostgreSQL.
  3. Retrouver sa réservation (`/my-booking`) avec référence + email (`POST /api/espace-passager/recherche`).

## Séquence 3 — Espace Passager Isolé (1:10 – 1:45)
- **À l’écran :**
  1. Connexion sur `/connexion` avec `yasmine.benali@passenger.test` (`POST /api/auth/login` → JWT `ROLE_PASSENGER`).
  2. Redirection vers `/passenger-portal` (`GET /api/passenger-portal/overview`) : prochain vol, enregistrement en ligne (`POST /api/passenger-portal/billets/{id}/enregistrement`), suivi des bagages (`GET /api/passenger-portal/bagages`).
  3. Preuve d’isolation : tentative d’accès à `/staff` ou `/api/analytics/overview` bloquée (`403 Forbidden`).

## Séquence 4 — Portail Admin & AOCC Operations Control Center (1:45 – 2:45)
- **À l’écran :**
  1. Connexion sur `/connexion` avec `admin@airport.tn` → `/staff`.
  2. Tableau de bord AOCC (`GET /api/analytics/overview`) : Total Flights, Arrivals/Departures, Departure OTP, graphiques Arrival/Departure Demand, tableau Turnarounds avec barre de progression PAX, filtres 24h/7j/30j/90j et export CSV (`/api/analytics/export.csv`).
  3. Démonstration CRUD + Persistance DB : ouverture de **Passagers** (`/passengers`) ou **Opérations** (`/operations/vols`), affichage des données créées lors de la réservation invité de la Séquence 2, et modification d’un bloc CMS (`/admin/cms`) répercutée côté public.
