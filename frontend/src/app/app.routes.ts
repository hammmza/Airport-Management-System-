import { Routes } from '@angular/router';

import { permissionGuard } from './core/auth/permission.guard';
import { Layout } from './core/layout/layout';
import { PublicLayout } from './core/layout/public-layout/public-layout';

/**
 * URL -> page map.
 *
 * Clearly separates:
 *  1. Public DJE Airport Website (PublicLayout, no login required)
 *  2. Staff Authentication (/connexion)
 *  3. Protected Staff Portal (Layout, permissionGuard + backend JWT)
 */
export const routes: Routes = [
  // ---------- 1. Public Airport Website ----------
  {
    path: '',
    component: PublicLayout,
    children: [
      {
        path: '',
        title: 'DJE Airport — Aéroport International de Djerba–Zarzis',
        loadComponent: () =>
          import('./features/public/home/public-home').then((m) => m.PublicHome),
      },
      {
        path: 'flights',
        title: 'Tableau des vols — DJE Airport',
        loadComponent: () =>
          import('./features/public/flights/public-flights').then((m) => m.PublicFlights),
      },
      {
        path: 'flights/:id',
        title: 'Détails du vol — DJE Airport',
        loadComponent: () =>
          import('./features/public/flights/public-flight-detail').then(
            (m) => m.PublicFlightDetail,
          ),
      },
      {
        path: 'booking',
        title: 'Réservation (Démo) — DJE Airport',
        loadComponent: () =>
          import('./features/public/booking/public-booking').then((m) => m.PublicBooking),
      },
      {
        path: 'my-booking',
        title: 'Gérer ma réservation — DJE Airport',
        loadComponent: () =>
          import('./features/public/booking/public-my-booking').then((m) => m.PublicMyBooking),
      },
      {
        path: 'airlines',
        title: 'Compagnies aériennes — DJE Airport',
        loadComponent: () =>
          import('./features/public/pages/public-airlines').then((m) => m.PublicAirlines),
      },
      {
        path: 'services',
        title: 'Services de l’aéroport — DJE Airport',
        data: { topic: 'overview' },
        loadComponent: () =>
          import('./features/public/pages/public-services').then((m) => m.PublicServices),
      },
      {
        path: 'services/parking',
        title: 'Parking — DJE Airport',
        data: { topic: 'parking' },
        loadComponent: () =>
          import('./features/public/pages/public-services').then((m) => m.PublicServices),
      },
      {
        path: 'services/transport',
        title: 'Transports — DJE Airport',
        data: { topic: 'transport' },
        loadComponent: () =>
          import('./features/public/pages/public-services').then((m) => m.PublicServices),
      },
      {
        path: 'services/baggage',
        title: 'Bagages — DJE Airport',
        data: { topic: 'baggage' },
        loadComponent: () =>
          import('./features/public/pages/public-services').then((m) => m.PublicServices),
      },
      {
        path: 'services/assistance',
        title: 'Assistance PMR — DJE Airport',
        data: { topic: 'assistance' },
        loadComponent: () =>
          import('./features/public/pages/public-services').then((m) => m.PublicServices),
      },
      {
        path: 'services/shops',
        title: 'Boutiques & Duty Free — DJE Airport',
        data: { topic: 'shops' },
        loadComponent: () =>
          import('./features/public/pages/public-services').then((m) => m.PublicServices),
      },
      {
        path: 'services/restaurants',
        title: 'Cafés & Restauration — DJE Airport',
        data: { topic: 'restaurants' },
        loadComponent: () =>
          import('./features/public/pages/public-services').then((m) => m.PublicServices),
      },
      {
        path: 'airport-access',
        title: 'Accès & Transports — DJE Airport',
        loadComponent: () =>
          import('./features/public/pages/public-access').then((m) => m.PublicAccess),
      },
      {
        path: 'airport-information',
        title: 'Informations pratiques — DJE Airport',
        loadComponent: () =>
          import('./features/public/pages/public-info').then((m) => m.PublicInfo),
      },
      {
        path: 'gallery',
        title: 'Galerie photo — DJE Airport',
        loadComponent: () =>
          import('./features/public/pages/public-gallery').then((m) => m.PublicGallery),
      },
      {
        path: 'travel-guide',
        title: 'Découvrir Djerba — DJE Airport',
        loadComponent: () =>
          import('./features/public/pages/public-travel-guide').then((m) => m.PublicTravelGuide),
      },
      {
        path: 'announcements',
        title: 'Annonces — DJE Airport',
        loadComponent: () =>
          import('./features/public/pages/public-announcements').then((m) => m.PublicAnnouncements),
      },
      {
        path: 'contact',
        title: 'Contact — DJE Airport',
        loadComponent: () =>
          import('./features/public/pages/public-contact').then((m) => m.PublicContact),
      },
    ],
  },

  // ---------- 2. Staff & Passenger Login ----------
  {
    path: 'connexion',
    title: 'Connexion — DJE Airport',
    loadComponent: () => import('./features/auth/login/login').then((m) => m.Login),
  },

  // ---------- 2b. Authenticated Passenger Portal (Isolated) ----------
  {
    path: 'passenger-portal',
    title: 'Espace Passager — DJE Airport',
    canActivate: [permissionGuard],
    data: { permission: 'PASSENGER_PORTAL' },
    loadComponent: () =>
      import('./features/passenger-portal/passenger-portal').then((m) => m.PassengerPortal),
  },

  // ---------- 3. Private Staff Management Portal ----------
  {
    path: '',
    component: Layout,
    canActivate: [permissionGuard],
    children: [
      {
        path: 'staff',
        title: 'Tableau de bord des opérations — DJE Airport',
        loadComponent: () =>
          import('./features/staff/dashboard/staff-dashboard').then((m) => m.StaffDashboard),
      },
      {
        path: 'admin/cms',
        title: 'Gestion du contenu (CMS) — DJE Airport',
        canActivate: [permissionGuard],
        data: { permission: 'CMS_GERER' },
        loadComponent: () =>
          import('./features/staff/cms/staff-cms').then((m) => m.StaffCms),
      },
      {
        path: 'passengers',
        loadChildren: () =>
          import('./features/passengers/passengers.routes').then((m) => m.PASSENGERS_ROUTES),
      },
      {
        path: 'operations',
        canActivate: [permissionGuard],
        data: { permission: 'VOLS_LIRE' },
        loadChildren: () =>
          import('./features/operations/operations.routes').then((m) => m.OPERATIONS_ROUTES),
      },
      {
        path: 'parking',
        canActivate: [permissionGuard],
        data: { permission: 'PARKING_LIRE' },
        loadChildren: () =>
          import('./features/parking/parking.routes').then((m) => m.PARKING_ROUTES),
      },
      {
        path: 'facturation',
        canActivate: [permissionGuard],
        data: { permission: 'FACTURATION_LIRE' },
        loadChildren: () =>
          import('./features/facturation/facturation.routes').then((m) => m.FACTURATION_ROUTES),
      },
      {
        path: 'stocks',
        canActivate: [permissionGuard],
        data: { permission: 'STOCKS_LIRE' },
        loadChildren: () => import('./features/stocks/stocks.routes').then((m) => m.STOCKS_ROUTES),
      },
      {
        path: 'fret',
        canActivate: [permissionGuard],
        data: { permission: 'FRET_LIRE' },
        loadChildren: () => import('./features/fret/fret.routes').then((m) => m.FRET_ROUTES),
      },
      {
        path: 'communication',
        canActivate: [permissionGuard],
        data: { permission: 'COMMUNICATION_GERER' },
        loadChildren: () =>
          import('./features/fret/fret.routes').then((m) => m.COMMUNICATION_ROUTES),
      },
      {
        path: 'rh',
        canActivate: [permissionGuard],
        data: { permission: 'RH_LIRE' },
        loadChildren: () => import('./features/rh/rh.routes').then((m) => m.RH_ROUTES),
      },
      {
        path: 'admin',
        canActivate: [permissionGuard],
        data: { permission: 'UTILISATEURS_GERER' },
        loadChildren: () => import('./features/rh/rh.routes').then((m) => m.ADMIN_ROUTES),
      },
      {
        path: 'journal',
        canActivate: [permissionGuard],
        data: { permission: 'JOURNAL_LIRE' },
        loadChildren: () => import('./features/rh/rh.routes').then((m) => m.JOURNAL_ROUTES),
      },
      {
        path: 'maintenance',
        canActivate: [permissionGuard],
        data: { permission: 'MAINTENANCE_LIRE' },
        loadChildren: () =>
          import('./features/maintenance/maintenance.routes').then((m) => m.MAINTENANCE_ROUTES),
      },
      {
        path: 'incidents',
        canActivate: [permissionGuard],
        data: { permission: 'INCIDENTS_LIRE' },
        loadChildren: () =>
          import('./features/maintenance/maintenance.routes').then((m) => m.INCIDENTS_ROUTES),
      },
      {
        path: 'signalement',
        canActivate: [permissionGuard],
        data: { permission: 'INCIDENTS_DECLARER' },
        loadChildren: () =>
          import('./features/maintenance/maintenance.routes').then((m) => m.SIGNALEMENT_ROUTES),
      },
      {
        path: 'notifications',
        loadChildren: () =>
          import('./features/fret/fret.routes').then((m) => m.MES_NOTIFICATIONS_ROUTES),
      },
      {
        path: 'mon-compte',
        title: 'Mon compte — DJE Airport',
        loadComponent: () => import('./features/compte/mon-compte').then((m) => m.MonCompte),
      },
      {
        path: 'annonces',
        loadChildren: () => import('./features/fret/fret.routes').then((m) => m.ANNONCES_ROUTES),
      },
    ],
  },

  // Any unknown URL shows a "page not found" page (must stay last).
  {
    path: '**',
    title: 'Page introuvable — DJE Airport',
    loadComponent: () => import('./features/not-found/not-found').then((m) => m.NotFound),
  },
];
