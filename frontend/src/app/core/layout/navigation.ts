import { IconName } from '../../shared/components/icon/icons';
import { Permission } from '../auth/auth.model';

/**
 * The sidebar menu, written as data instead of HTML.
 * To add a page to the menu, add one object here: no HTML to change.
 * The layout also uses this list to build the breadcrumb of the top bar.
 */
export interface NavItem {
  label: string;
  route: string;
  icon: IconName;
  /** true = highlighted only on this exact URL, not on its sub-pages. */
  exact?: boolean;
  /** Shown only to users who have this permission (no permission = public page). */
  permission?: Permission;
}

export interface NavSection {
  /** Shown above the items. Empty for the first section (dashboard). */
  title: string;
  items: NavItem[];
}

/** Modules of the work plan that are not built yet (shown greyed out, not clickable). */
export interface PlannedModule {
  label: string;
  icon: IconName;
}

/** A menu section of a staff module: every entry needs the same permission. */
function staffSection(
  title: string,
  permission: Permission,
  items: [label: string, route: string, icon: IconName][],
): NavSection {
  return {
    title,
    items: items.map(([label, route, icon]) => ({ label, route, icon, permission })),
  };
}

export const NAVIGATION: NavSection[] = [
  {
    title: '',
    items: [
      { label: 'Tableau de bord', route: '/staff', icon: 'layout-dashboard', exact: true },
      { label: 'Site public DJE', route: '/', icon: 'plane', exact: true },
    ],
  },
  {
    title: 'Voyageurs',
    items: [
      { label: 'Vols et horaires', route: '/passengers/vols', icon: 'plane-takeoff' },
      { label: 'Espace passager', route: '/passengers/espace', icon: 'id-card' },
    ],
  },
  {
    title: 'Passagers et billets',
    items: [
      { label: 'Passagers', route: '/passengers', icon: 'users', exact: true },
      { label: 'Réservations', route: '/passengers/reservations', icon: 'ticket' },
      { label: 'Bagages', route: '/passengers/bagages', icon: 'luggage' },
    ],
  },
  {
    title: 'Départ',
    items: [
      { label: 'Embarquement', route: '/passengers/embarquement', icon: 'door-open' },
      { label: 'Points de contrôle', route: '/passengers/points-controle', icon: 'shield-check' },
    ],
  },
  {
    title: 'Relation client',
    items: [
      { label: 'Assistance', route: '/passengers/assistances', icon: 'accessibility' },
      { label: 'Réclamations', route: '/passengers/reclamations', icon: 'message-square-warning' },
      { label: 'Objets trouvés', route: '/passengers/objets-trouves', icon: 'package-search' },
      { label: 'Avis', route: '/passengers/avis', icon: 'star' },
    ],
  },
  // ---------- staff modules: shown only with the permission (see visibleNavigation) ----------
  {
    title: 'Informations',
    items: [{ label: 'Annonces', route: '/annonces', icon: 'info' }],
  },
  staffSection('Vols et opérations', 'VOLS_LIRE', [
    ['Vols du jour', '/operations/vols-du-jour', 'plane-takeoff'],
    ['Vols et horaires', '/operations/vols', 'calendar'],
    ['Flotte', '/operations/flotte', 'plane'],
    ['Pistes et créneaux', '/operations/pistes', 'clock'],
    ['Portes et stationnement', '/operations/portes', 'door-open'],
    ['Infrastructures', '/operations/infrastructures', 'map-pin'],
    ['Assistance au sol', '/operations/assistance-sol', 'hand-helping'],
    ['Équipages', '/operations/equipages', 'users'],
    ['Escales', '/operations/escales', 'rotate-ccw'],
  ]),
  staffSection('Parking et transports', 'PARKING_LIRE', [
    ['Entrées et sorties', '/parking/entrees-sorties', 'car-front'],
    ['Réservations de places', '/parking/reservations', 'ticket'],
    ['Parkings et tarifs', '/parking/parkings', 'map-pin'],
    ['Navettes', '/parking/navettes', 'clock'],
    ['Demandes de transport', '/parking/demandes', 'hand-helping'],
    ['Transporteurs', '/parking/transporteurs', 'users'],
    ['Location de véhicules', '/parking/location', 'credit-card'],
  ]),
  staffSection('Facturation', 'FACTURATION_LIRE', [
    ['Factures et tableau de bord', '/facturation/factures', 'receipt-text'],
    ['Prestations à facturer', '/facturation/prestations', 'ticket'],
    ['Clients, contrats et baux', '/facturation/commercial', 'users'],
    ['Barèmes tarifaires', '/facturation/baremes', 'filter'],
    ['Budgets et dépenses', '/facturation/budgets', 'database'],
  ]),
  staffSection('Achats et stocks', 'STOCKS_LIRE', [
    ['Stocks et alertes', '/stocks/etat', 'package'],
    ['Mouvements de stock', '/stocks/mouvements', 'refresh-cw'],
    ['Commandes et réceptions', '/stocks/achats', 'receipt-text'],
    ['Articles et fournisseurs', '/stocks/referentiel', 'database'],
  ]),
  staffSection('Fret', 'FRET_LIRE', [
    ['Expéditions', '/fret/expeditions', 'package'],
    ['Tâches de fret', '/fret/taches', 'check'],
    ['Suivi des expéditions', '/fret/suivi', 'map-pin'],
  ]),
  staffSection('Communication', 'COMMUNICATION_GERER', [
    ['Annonces aéroport', '/communication/annonces', 'message-square-warning'],
    ['Notifications envoyées', '/communication/notifications', 'bell'],
  ]),
  staffSection('Maintenance', 'MAINTENANCE_LIRE', [
    ['Équipements et préventif', '/maintenance/equipements', 'database'],
    ['Ordres de travail', '/maintenance/ordres', 'check'],
    ['Inspections', '/maintenance/inspections', 'shield-check'],
    ['Exercices d’urgence', '/maintenance/exercices', 'accessibility'],
  ]),
  staffSection('Incidents', 'INCIDENTS_LIRE', [
    ['Incidents', '/incidents/liste', 'message-square-warning'],
    ['Historique des incidents', '/incidents/historique', 'clock'],
    ['Catégories', '/incidents/categories', 'filter'],
  ]),
  staffSection('Signalement', 'INCIDENTS_DECLARER', [
    ['Signaler un incident', '/signalement', 'message-square-warning'],
  ]),
  staffSection('Ressources humaines', 'RH_LIRE', [
    ['Personnel', '/rh/personnel', 'users'],
    ['Compétences et formations', '/rh/formations', 'shield-check'],
    ['Plannings', '/rh/plannings', 'calendar'],
    ['Pointages', '/rh/pointages', 'clock'],
    ['Congés', '/rh/conges', 'ticket'],
    ['Badges et accès', '/rh/acces', 'id-card'],
  ]),
  staffSection('Administration', 'UTILISATEURS_GERER', [
    ['Comptes utilisateurs', '/admin/utilisateurs', 'users'],
    ['Rôles et permissions', '/admin/roles', 'shield-check'],
  ]),
  staffSection('Contenu du site (CMS)', 'CMS_GERER', [
    ['Gestion du contenu', '/admin/cms', 'database'],
  ]),
  staffSection('Historique', 'JOURNAL_LIRE', [
    ['Actions', '/journal/actions', 'database'],
    ['Accès aux zones', '/journal/acces', 'door-open'],
  ]),
];

/** Modules of the work plan that are not built yet: none left (the list stays for future modules). */
export const PLANNED_MODULES: PlannedModule[] = [];

/** The menu without the entries the user may not open (sections left empty disappear). */
export function visibleNavigation(
  sections: NavSection[],
  hasPermission: (permission: Permission) => boolean,
): NavSection[] {
  return sections
    .map((section) => ({
      ...section,
      items: section.items.filter((item) => !item.permission || hasPermission(item.permission)),
    }))
    .filter((section) => section.items.length > 0);
}

/** The section and item that match a URL (longest matching route wins). */
export function findNavItem(url: string): { section: NavSection; item: NavItem } | null {
  const path = url.split(/[?#]/)[0];
  let best: { section: NavSection; item: NavItem } | null = null;
  for (const section of NAVIGATION) {
    for (const item of section.items) {
      const matches =
        item.route === '/'
          ? path === '/'
          : path === item.route || path.startsWith(item.route + '/');
      if (matches && (!best || item.route.length > best.item.route.length)) {
        best = { section, item };
      }
    }
  }
  return best;
}
