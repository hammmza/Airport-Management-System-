import { CrudConfig, CrudField, enumOptions } from '../../shared/crud/crud.model';

/**
 * Screens of the "Achats et stocks" module (/api/stocks). Writing needs STOCKS_GERER.
 * Quantities in stock only change through movements: receptions of sent orders,
 * exits, inventory counts and transfers.
 */

const W = 'STOCKS_GERER' as const;

const CATEGORIE = {
  PIECE_DETACHEE: 'Pièce détachée',
  CONSOMMABLE: 'Consommable',
  CARBURANT: 'Carburant',
  FOURNITURE: 'Fourniture',
  EQUIPEMENT_SECURITE: 'Équipement de sécurité',
};
const UNITE = { UNITE: 'Unité', LITRE: 'Litre', KG: 'kg', CARTON: 'Carton', METRE: 'Mètre' };
const TYPE_MOUVEMENT = {
  RECEPTION: 'Réception',
  SORTIE: 'Sortie',
  INVENTAIRE: 'Inventaire',
  TRANSFERT: 'Transfert',
};
const TYPE_MOUVEMENT_BADGE = {
  RECEPTION: 'badge-success',
  SORTIE: 'badge-warning',
  INVENTAIRE: 'badge-info',
  TRANSFERT: 'badge-neutral',
};
const STATUT_COMMANDE = {
  BROUILLON: 'Brouillon',
  ENVOYEE: 'Envoyée',
  PARTIELLEMENT_RECUE: 'Reçue en partie',
  RECUE: 'Reçue',
  ANNULEE: 'Annulée',
};
const STATUT_COMMANDE_BADGE = {
  BROUILLON: 'badge-neutral',
  ENVOYEE: 'badge-info',
  PARTIELLEMENT_RECUE: 'badge-warning',
  RECUE: 'badge-success',
  ANNULEE: 'badge-danger',
};

const ARTICLE_FIELD: CrudField = {
  key: 'articleId',
  label: 'Article',
  type: 'select',
  required: true,
  optionsUrl: '/stocks/articles',
  optionLabel: (a) => String(a['libelle']),
};
const ENTREPOT_FIELD: CrudField = {
  key: 'entrepotId',
  label: 'Entrepôt',
  type: 'select',
  required: true,
  optionsUrl: '/stocks/entrepots',
};
const QUANTITE = (key: string, label: string): CrudField => ({
  key,
  label,
  type: 'number',
  required: true,
  min: 0,
  step: 0.001,
});
const ACTIF: CrudField = { key: 'actif', label: 'Actif', type: 'checkbox', default: true };

/** Statuses on which an order can still be received. */
const A_RECEVOIR = ['ENVOYEE', 'PARTIELLEMENT_RECUE'];

// ===================== stock =====================

export const STOCKS: CrudConfig = {
  title: 'Stocks par entrepôt',
  subtitle:
    'Les quantités viennent des mouvements enregistrés : réceptions, sorties, inventaires, transferts.',
  endpoint: '/stocks/stocks',
  entityLabel: 'stock',
  dashboardEndpoint: '/stocks/tableau-de-bord',
  canCreate: false,
  canEdit: false,
  canDelete: false,
  searchPlaceholder: 'Référence ou désignation',
  columns: [
    { key: 'articleReference', label: 'Référence', strong: true },
    { key: 'articleDesignation', label: 'Article' },
    { key: 'entrepotCode', label: 'Entrepôt' },
    { key: 'quantite', label: 'Quantité', format: 'number' },
    { key: 'unite', label: 'Unité', labels: UNITE },
    { key: 'seuilAlerte', label: 'Seuil (total)', format: 'number' },
    { key: 'valeur', label: 'Valeur', format: 'money' },
  ],
  fields: [],
  filters: [
    { key: 'entrepotId', label: 'Entrepôt', optionsUrl: '/stocks/entrepots' },
    {
      key: 'articleId',
      label: 'Article',
      optionsUrl: '/stocks/articles',
      optionLabel: (a) => String(a['libelle']),
    },
  ],
};

export const ALERTES: CrudConfig = {
  title: 'Alertes de stock faible',
  subtitle: 'Articles dont le stock total (tous entrepôts) est au seuil d’alerte ou en dessous.',
  endpoint: '/stocks/articles',
  entityLabel: 'article',
  initialFilters: () => ({ alerte: 'true' }),
  canCreate: false,
  canEdit: false,
  canDelete: false,
  columns: [
    { key: 'reference', label: 'Référence', strong: true },
    { key: 'designation', label: 'Article' },
    { key: 'stockTotal', label: 'Stock total', format: 'number' },
    { key: 'seuilAlerte', label: 'Seuil', format: 'number' },
    { key: 'unite', label: 'Unité', labels: UNITE },
  ],
  fields: [],
  filters: [
    {
      key: 'alerte',
      label: 'Affichage',
      options: [{ value: 'true', label: 'En alerte seulement' }],
    },
  ],
  emptyMessage: 'Aucun article sous son seuil d’alerte.',
};

export const MOUVEMENTS: CrudConfig = {
  title: 'Mouvements de stock',
  subtitle:
    'Sortie, inventaire (quantité comptée : l’écart est enregistré) ou transfert. Les entrées viennent des réceptions.',
  endpoint: '/stocks/mouvements',
  entityLabel: 'mouvement',
  writePermission: W,
  canEdit: false,
  canDelete: false,
  searchPlaceholder: 'Article, référence, motif…',
  columns: [
    { key: 'dateMouvement', label: 'Date', format: 'datetime' },
    { key: 'articleReference', label: 'Article', strong: true },
    { key: 'entrepotCode', label: 'Entrepôt' },
    {
      key: 'typeMouvement',
      label: 'Type',
      format: 'badge',
      labels: TYPE_MOUVEMENT,
      badges: TYPE_MOUVEMENT_BADGE,
    },
    { key: 'quantite', label: 'Quantité', format: 'number' },
    { key: 'reference', label: 'Pièce' },
    { key: 'motif', label: 'Motif' },
    { key: 'auteur', label: 'Par' },
  ],
  fields: [
    ARTICLE_FIELD,
    ENTREPOT_FIELD,
    {
      key: 'typeMouvement',
      label: 'Type',
      type: 'select',
      required: true,
      options: [
        { value: 'SORTIE', label: 'Sortie' },
        { value: 'INVENTAIRE', label: 'Inventaire (quantité comptée)' },
        { value: 'TRANSFERT', label: 'Transfert' },
      ],
    },
    QUANTITE('quantite', 'Quantité'),
    {
      key: 'entrepotDestinationId',
      label: 'Entrepôt de destination',
      type: 'select',
      optionsUrl: '/stocks/entrepots',
      hint: 'Pour un transfert seulement.',
    },
    { key: 'motif', label: 'Motif', type: 'text', maxLength: 200 },
  ],
  filters: [
    { key: 'type', label: 'Type', options: enumOptions(TYPE_MOUVEMENT) },
    { key: 'entrepotId', label: 'Entrepôt', optionsUrl: '/stocks/entrepots' },
  ],
};

// ===================== purchases =====================

export const COMMANDES: CrudConfig = {
  title: "Commandes d'achat",
  subtitle:
    'Une commande ne change pas le stock : seules les réceptions (partielles ou complètes) le font.',
  endpoint: '/stocks/commandes',
  entityLabel: 'commande',
  writePermission: W,
  searchPlaceholder: 'Numéro ou fournisseur',
  canEdit: (r) => r['statut'] === 'BROUILLON',
  canDelete: (r) => r['statut'] === 'BROUILLON',
  columns: [
    { key: 'numero', label: 'Numéro', strong: true },
    { key: 'fournisseurNom', label: 'Fournisseur' },
    { key: 'entrepotCode', label: 'Livraison' },
    { key: 'dateCommande', label: 'Commandée le', format: 'date' },
    { key: 'dateLivraisonPrevue', label: 'Livraison prévue', format: 'date' },
    { key: 'totalHt', label: 'Total HT', format: 'money' },
    {
      key: 'statut',
      label: 'Statut',
      format: 'badge',
      labels: STATUT_COMMANDE,
      badges: STATUT_COMMANDE_BADGE,
    },
  ],
  fields: [
    {
      key: 'fournisseurId',
      label: 'Fournisseur',
      type: 'select',
      required: true,
      optionsUrl: '/stocks/fournisseurs',
      optionLabel: (f) => String(f['libelle']),
    },
    { ...ENTREPOT_FIELD, label: 'Entrepôt de livraison' },
    { key: 'dateCommande', label: 'Date de commande', type: 'date', required: true },
    {
      key: 'dateLivraisonPrevue',
      label: 'Livraison prévue',
      type: 'date',
      hint: 'Vide : date de commande + délai du fournisseur.',
    },
    { key: 'commentaire', label: 'Commentaire', type: 'text', maxLength: 300 },
  ],
  filters: [
    { key: 'statut', label: 'Statut', options: enumOptions(STATUT_COMMANDE) },
    {
      key: 'fournisseurId',
      label: 'Fournisseur',
      optionsUrl: '/stocks/fournisseurs',
      optionLabel: (f) => String(f['libelle']),
    },
  ],
  actions: [
    {
      label: 'Envoyer',
      path: (r) => `${r.id}/envoi`,
      visible: (r) => r['statut'] === 'BROUILLON',
      confirm: 'Une commande envoyée ne peut plus être modifiée.',
      success: 'Commande envoyée',
    },
    {
      label: 'Tout réceptionner',
      path: (r) => `${r.id}/reception`,
      visible: (r) => A_RECEVOIR.includes(String(r['statut'])),
      fields: [
        { key: 'bonLivraison', label: 'Bon de livraison', type: 'text', maxLength: 40 },
        { key: 'commentaire', label: 'Commentaire', type: 'text', maxLength: 300 },
      ],
      success: 'Réception enregistrée : le stock est mis à jour',
    },
    {
      label: 'Annuler',
      path: (r) => `${r.id}/annulation`,
      visible: (r) => r['statut'] === 'BROUILLON' || r['statut'] === 'ENVOYEE',
      confirm: 'La commande sera annulée.',
      danger: true,
      success: 'Commande annulée',
    },
  ],
  links: [
    {
      label: 'Lignes',
      route: () => '/stocks/achats/lignes',
      queryParams: (r) => ({ commandeId: r.id }),
    },
  ],
};

export const LIGNES_COMMANDE: CrudConfig = {
  title: 'Lignes de commande',
  subtitle:
    '« Réceptionner » enregistre une livraison partielle ; jamais plus que le reste à recevoir.',
  endpoint: '/stocks/lignes-commande',
  entityLabel: 'ligne',
  writePermission: W,
  canEdit: (r) => r['commandeStatut'] === 'BROUILLON',
  canDelete: (r) => r['commandeStatut'] === 'BROUILLON',
  columns: [
    { key: 'commandeNumero', label: 'Commande', strong: true },
    { key: 'articleLibelle', label: 'Article' },
    { key: 'quantiteCommandee', label: 'Commandé', format: 'number' },
    { key: 'quantiteRecue', label: 'Reçu', format: 'number' },
    { key: 'resteARecevoir', label: 'Reste', format: 'number' },
    { key: 'prixUnitaire', label: 'Prix unitaire', format: 'money' },
    { key: 'montantHt', label: 'Montant HT', format: 'money' },
  ],
  fields: [
    {
      key: 'commandeId',
      label: 'Commande (brouillon)',
      type: 'select',
      required: true,
      optionsUrl: '/stocks/commandes?statut=BROUILLON',
      optionLabel: (c) => String(c['libelle']),
    },
    ARTICLE_FIELD,
    QUANTITE('quantiteCommandee', 'Quantité commandée'),
    QUANTITE('prixUnitaire', 'Prix unitaire (DT)'),
  ],
  filters: [
    {
      key: 'commandeId',
      label: 'Commande',
      optionsUrl: '/stocks/commandes',
      optionLabel: (c) => String(c['libelle']),
    },
    { key: 'aRecevoir', label: 'Affichage', options: [{ value: 'true', label: 'À recevoir' }] },
  ],
  actions: [
    {
      label: 'Réceptionner',
      path: (r) => `${r.id}/reception`,
      visible: (r) =>
        A_RECEVOIR.includes(String(r['commandeStatut'])) && Number(r['resteARecevoir']) > 0,
      fields: [
        QUANTITE('quantite', 'Quantité reçue'),
        { key: 'bonLivraison', label: 'Bon de livraison', type: 'text', maxLength: 40 },
      ],
      success: 'Réception enregistrée : le stock est mis à jour',
    },
  ],
};

export const RECEPTIONS: CrudConfig = {
  title: 'Réceptions',
  endpoint: '/stocks/receptions',
  entityLabel: 'réception',
  canCreate: false,
  canEdit: false,
  canDelete: false,
  columns: [
    { key: 'numero', label: 'Réception', strong: true },
    { key: 'commandeNumero', label: 'Commande' },
    { key: 'fournisseurNom', label: 'Fournisseur' },
    { key: 'dateReception', label: 'Date', format: 'datetime' },
    { key: 'bonLivraison', label: 'Bon de livraison' },
    { key: 'recuPar', label: 'Reçu par' },
  ],
  fields: [],
  links: [
    {
      label: 'Détail',
      route: () => '/stocks/achats/lignes-reception',
      queryParams: (r) => ({ receptionId: r.id }),
    },
  ],
};

export const LIGNES_RECEPTION: CrudConfig = {
  title: 'Détail des réceptions',
  endpoint: '/stocks/lignes-reception',
  entityLabel: 'ligne',
  canCreate: false,
  canEdit: false,
  canDelete: false,
  columns: [
    { key: 'receptionNumero', label: 'Réception', strong: true },
    { key: 'articleLibelle', label: 'Article' },
    { key: 'quantiteRecue', label: 'Quantité reçue', format: 'number' },
  ],
  fields: [],
  filters: [
    {
      key: 'receptionId',
      label: 'Réception',
      optionsUrl: '/stocks/receptions',
      optionLabel: (r) => String(r['numero']),
    },
  ],
};

// ===================== reference data =====================

export const ARTICLES: CrudConfig = {
  title: 'Articles',
  subtitle: 'Le stock n’est pas modifiable ici ; le prix moyen est recalculé à chaque réception.',
  endpoint: '/stocks/articles',
  entityLabel: 'article',
  writePermission: W,
  searchPlaceholder: 'Référence ou désignation',
  columns: [
    { key: 'reference', label: 'Référence', strong: true },
    { key: 'designation', label: 'Désignation' },
    { key: 'categorie', label: 'Catégorie', labels: CATEGORIE },
    { key: 'stockTotal', label: 'Stock', format: 'number' },
    { key: 'seuilAlerte', label: 'Seuil', format: 'number' },
    {
      key: 'enAlerte',
      label: 'Alerte',
      format: 'badge',
      labels: { true: 'Stock faible', false: 'OK' },
      badges: { true: 'badge-danger', false: 'badge-success' },
    },
    { key: 'prixUnitaireMoyen', label: 'Prix moyen', format: 'money' },
  ],
  fields: [
    { key: 'reference', label: 'Référence', type: 'text', required: true, maxLength: 20 },
    { key: 'designation', label: 'Désignation', type: 'text', required: true, maxLength: 150 },
    {
      key: 'categorie',
      label: 'Catégorie',
      type: 'select',
      required: true,
      options: enumOptions(CATEGORIE),
    },
    { key: 'unite', label: 'Unité', type: 'select', required: true, options: enumOptions(UNITE) },
    { ...QUANTITE('seuilAlerte', "Seuil d'alerte"), default: 0 },
    ACTIF,
  ],
  filters: [{ key: 'categorie', label: 'Catégorie', options: enumOptions(CATEGORIE) }],
};

export const ENTREPOTS: CrudConfig = {
  title: 'Entrepôts',
  endpoint: '/stocks/entrepots',
  entityLabel: 'entrepôt',
  writePermission: W,
  columns: [
    { key: 'code', label: 'Code', strong: true },
    { key: 'nom', label: 'Nom' },
    { key: 'terminalCode', label: 'Terminal' },
    { key: 'adresse', label: 'Adresse' },
    { key: 'actif', label: 'Actif', format: 'bool' },
  ],
  fields: [
    { key: 'code', label: 'Code', type: 'text', required: true, maxLength: 10 },
    { key: 'nom', label: 'Nom', type: 'text', required: true, maxLength: 100 },
    { key: 'terminalId', label: 'Terminal', type: 'select', optionsUrl: '/operations/terminaux' },
    { key: 'adresse', label: 'Adresse', type: 'text', maxLength: 200 },
    ACTIF,
  ],
};

export const FOURNISSEURS: CrudConfig = {
  title: 'Fournisseurs',
  endpoint: '/stocks/fournisseurs',
  entityLabel: 'fournisseur',
  writePermission: W,
  searchPlaceholder: 'Nom ou code',
  columns: [
    { key: 'code', label: 'Code', strong: true },
    { key: 'raisonSociale', label: 'Raison sociale' },
    { key: 'email', label: 'Email' },
    { key: 'telephone', label: 'Téléphone' },
    { key: 'delaiLivraisonJours', label: 'Délai (jours)', format: 'number' },
    { key: 'actif', label: 'Actif', format: 'bool' },
  ],
  fields: [
    { key: 'code', label: 'Code', type: 'text', required: true, maxLength: 15 },
    { key: 'raisonSociale', label: 'Raison sociale', type: 'text', required: true, maxLength: 150 },
    { key: 'email', label: 'Email', type: 'email', maxLength: 150 },
    { key: 'telephone', label: 'Téléphone', type: 'text', maxLength: 20 },
    { key: 'adresse', label: 'Adresse', type: 'text', maxLength: 250 },
    {
      key: 'delaiLivraisonJours',
      label: 'Délai de livraison (jours)',
      type: 'number',
      min: 0,
      default: 7,
    },
    ACTIF,
  ],
};
