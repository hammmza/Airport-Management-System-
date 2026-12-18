import { CrudConfig, CrudField, Row, enumOptions } from '../../shared/crud/crud.model';

/**
 * Screens of the "Facturation et gestion commerciale" module (/api/facturation).
 * Writing needs FACTURATION_GERER. An invoice is a draft until validated; after that
 * only payments and credit notes change what remains due.
 */

const W = 'FACTURATION_GERER' as const;

// ---------- labels ----------

const STATUT_FACTURE = {
  BROUILLON: 'Brouillon',
  VALIDEE: 'Validée',
  PAYEE_PARTIELLEMENT: 'Payée en partie',
  PAYEE: 'Payée',
  ANNULEE: 'Annulée',
};
const STATUT_FACTURE_BADGE = {
  BROUILLON: 'badge-neutral',
  VALIDEE: 'badge-info',
  PAYEE_PARTIELLEMENT: 'badge-warning',
  PAYEE: 'badge-success',
  ANNULEE: 'badge-danger',
};
const MODE_REGLEMENT = {
  VIREMENT: 'Virement',
  CHEQUE: 'Chèque',
  ESPECES: 'Espèces',
  CARTE: 'Carte',
};
const TYPE_CLIENT = {
  COMPAGNIE: 'Compagnie aérienne',
  LOCATAIRE: 'Locataire',
  PRESTATAIRE: 'Prestataire',
  PARTICULIER: 'Particulier',
  AUTRE: 'Autre',
};
const TYPE_LOCAL = {
  BOUTIQUE: 'Boutique',
  RESTAURANT: 'Restaurant',
  BUREAU: 'Bureau',
  COMPTOIR: 'Comptoir',
  ENTREPOT: 'Entrepôt',
};
const STATUT_LOCAL = { LIBRE: 'Libre', LOUE: 'Loué', EN_TRAVAUX: 'En travaux' };
const STATUT_LOCAL_BADGE = {
  LIBRE: 'badge-success',
  LOUE: 'badge-info',
  EN_TRAVAUX: 'badge-warning',
};
const CATEGORIE_BAREME = {
  REDEVANCE_ATTERRISSAGE: "Redevance d'atterrissage",
  REDEVANCE_STATIONNEMENT: 'Redevance de stationnement',
  REDEVANCE_PASSAGER: 'Redevance passager',
  LOYER: 'Loyer',
  SERVICE: 'Service',
  AUTRE: 'Autre',
};
const UNITE = {
  FORFAIT: 'Forfait',
  TONNE: 'Tonne',
  PASSAGER: 'Passager',
  HEURE: 'Heure',
  M2_MOIS: 'm² / mois',
  JOUR: 'Jour',
};
const STATUT_CONTRAT = {
  BROUILLON: 'Brouillon',
  ACTIF: 'Actif',
  RESILIE: 'Résilié',
  EXPIRE: 'Expiré',
};
const STATUT_CONTRAT_BADGE = {
  BROUILLON: 'badge-neutral',
  ACTIF: 'badge-success',
  RESILIE: 'badge-danger',
  EXPIRE: 'badge-neutral',
};
const STATUT_PRESTATION = { A_FACTURER: 'À facturer', FACTUREE: 'Facturée' };
const STATUT_PRESTATION_BADGE = { A_FACTURER: 'badge-warning', FACTUREE: 'badge-success' };
const STATUT_BUDGET = { PREVISIONNEL: 'Prévisionnel', VALIDE: 'Validé', CLOTURE: 'Clôturé' };
const STATUT_BUDGET_BADGE = {
  PREVISIONNEL: 'badge-neutral',
  VALIDE: 'badge-success',
  CLOTURE: 'badge-info',
};
const CATEGORIE_BUDGET = {
  PERSONNEL: 'Personnel',
  FONCTIONNEMENT: 'Fonctionnement',
  INVESTISSEMENT: 'Investissement',
  MAINTENANCE: 'Maintenance',
  AUTRE: 'Autre',
};
const STATUT_DEPENSE = { ENGAGEE: 'Engagée', PAYEE: 'Payée' };

// ---------- reusable fields ----------

const CLIENT_FIELD: CrudField = {
  key: 'clientId',
  label: 'Client',
  type: 'select',
  required: true,
  optionsUrl: '/facturation/clients',
  optionLabel: (c) => String(c['libelle']),
};
const TVA_FIELD: CrudField = {
  key: 'tauxTva',
  label: 'TVA (%)',
  type: 'number',
  min: 0,
  max: 100,
  step: 0.01,
  default: 19,
};
const MONTANT = (key: string, label: string, required = true): CrudField => ({
  key,
  label,
  type: 'number',
  required,
  min: 0,
  step: 0.001,
});
const factureLabel = (f: Row) => String(f['libelle']);

// ===================== invoices =====================

export const FACTURES: CrudConfig = {
  title: 'Factures',
  subtitle:
    'Le total vient toujours des lignes. Une facture validée ne se modifie plus : la correction passe par un avoir.',
  endpoint: '/facturation/factures',
  entityLabel: 'facture',
  writePermission: W,
  dashboardEndpoint: '/facturation/tableau-de-bord',
  searchPlaceholder: 'Numéro, client…',
  canEdit: (r) => r['statut'] === 'BROUILLON',
  canDelete: (r) => r['statut'] === 'BROUILLON',
  columns: [
    { key: 'libelle', label: 'Facture', strong: true },
    { key: 'dateEmission', label: 'Émise le', format: 'date' },
    { key: 'dateEcheance', label: 'Échéance', format: 'date' },
    { key: 'totalTtc', label: 'Total TTC', format: 'money' },
    { key: 'totalAvoirs', label: 'Avoirs', format: 'money' },
    { key: 'montantRegle', label: 'Réglé', format: 'money' },
    { key: 'resteDu', label: 'Reste dû', format: 'money' },
    {
      key: 'statut',
      label: 'Statut',
      format: 'badge',
      labels: STATUT_FACTURE,
      badges: STATUT_FACTURE_BADGE,
    },
  ],
  fields: [
    CLIENT_FIELD,
    {
      key: 'contratId',
      label: 'Contrat',
      type: 'select',
      optionsUrl: '/facturation/contrats',
      optionLabel: (c) => `${c['reference']} — ${c['clientNom']}`,
    },
    { key: 'dateEmission', label: "Date d'émission", type: 'date', required: true },
    { key: 'dateEcheance', label: 'Échéance', type: 'date', required: true },
    { key: 'commentaire', label: 'Commentaire', type: 'text', maxLength: 300 },
  ],
  filters: [
    { key: 'statut', label: 'Statut', options: enumOptions(STATUT_FACTURE) },
    { key: 'clientId', label: 'Client', optionsUrl: '/facturation/clients' },
    { key: 'enRetard', label: 'Retard', options: [{ value: 'true', label: 'En retard' }] },
  ],
  actions: [
    {
      label: 'Valider',
      path: (r) => `${r.id}/validation`,
      visible: (r) => r['statut'] === 'BROUILLON',
      confirm: 'Une facture validée reçoit un numéro et ne peut plus être modifiée.',
      success: 'Facture validée',
    },
    {
      label: 'Encaisser',
      path: (r) => `${r.id}/reglements`,
      visible: (r) => r['statut'] === 'VALIDEE' || r['statut'] === 'PAYEE_PARTIELLEMENT',
      body: (r) => ({ factureId: r.id }),
      fields: [
        {
          key: 'reference',
          label: 'Référence du paiement',
          type: 'text',
          required: true,
          maxLength: 40,
          hint: 'Unique : un même virement ne peut pas être saisi deux fois.',
        },
        { key: 'dateReglement', label: 'Date', type: 'date', required: true },
        MONTANT('montant', 'Montant (DT)'),
        {
          key: 'modeReglement',
          label: 'Mode',
          type: 'select',
          required: true,
          options: enumOptions(MODE_REGLEMENT),
        },
      ],
      success: 'Règlement enregistré',
    },
    {
      label: 'Avoir',
      path: (r) => `${r.id}/avoirs`,
      visible: (r) => r['statut'] === 'VALIDEE' || r['statut'] === 'PAYEE_PARTIELLEMENT',
      body: (r) => ({ factureId: r.id }),
      fields: [
        { key: 'motif', label: 'Motif', type: 'text', required: true, maxLength: 300 },
        MONTANT('montantHt', 'Montant HT (DT)'),
        { ...TVA_FIELD, required: true },
      ],
      success: 'Avoir émis',
    },
  ],
  links: [
    {
      label: 'Lignes',
      route: () => '/facturation/factures/lignes',
      queryParams: (r) => ({ factureId: r.id }),
    },
  ],
};

export const LIGNES_FACTURE: CrudConfig = {
  title: 'Lignes de facture',
  subtitle:
    'Seules les lignes d’un brouillon se modifient. Avec un barème, prix et TVA peuvent rester vides.',
  endpoint: '/facturation/lignes',
  entityLabel: 'ligne',
  writePermission: W,
  columns: [
    { key: 'designation', label: 'Désignation', strong: true },
    { key: 'quantite', label: 'Qté', format: 'number' },
    { key: 'prixUnitaire', label: 'Prix unitaire', format: 'money' },
    { key: 'tauxTva', label: 'TVA %', format: 'number' },
    { key: 'montantHt', label: 'HT', format: 'money' },
    { key: 'montantTva', label: 'TVA', format: 'money' },
    { key: 'montantTtc', label: 'TTC', format: 'money' },
  ],
  fields: [
    {
      key: 'factureId',
      label: 'Facture (brouillon)',
      type: 'select',
      required: true,
      optionsUrl: '/facturation/factures?statut=BROUILLON',
      optionLabel: factureLabel,
    },
    {
      key: 'baremeId',
      label: 'Barème',
      type: 'select',
      optionsUrl: '/facturation/baremes',
    },
    { key: 'designation', label: 'Désignation', type: 'text', required: true, maxLength: 200 },
    {
      key: 'quantite',
      label: 'Quantité',
      type: 'number',
      required: true,
      min: 0.001,
      step: 0.001,
      default: 1,
    },
    MONTANT('prixUnitaire', 'Prix unitaire (DT)', false),
    { ...TVA_FIELD, default: undefined },
  ],
  filters: [
    {
      key: 'factureId',
      label: 'Facture',
      optionsUrl: '/facturation/factures',
      optionLabel: factureLabel,
    },
  ],
};

export const REGLEMENTS: CrudConfig = {
  title: 'Règlements',
  subtitle: 'Un règlement enregistré ne se modifie ni ne se supprime ; sa référence est unique.',
  endpoint: '/facturation/reglements',
  entityLabel: 'règlement',
  writePermission: W,
  canEdit: false,
  canDelete: false,
  columns: [
    { key: 'reference', label: 'Référence', strong: true },
    { key: 'factureNumero', label: 'Facture' },
    { key: 'clientNom', label: 'Client' },
    { key: 'dateReglement', label: 'Date', format: 'date' },
    { key: 'modeReglement', label: 'Mode', labels: MODE_REGLEMENT },
    { key: 'montant', label: 'Montant', format: 'money' },
  ],
  fields: [
    {
      key: 'factureId',
      label: 'Facture',
      type: 'select',
      required: true,
      optionsUrl: '/facturation/factures',
      optionLabel: factureLabel,
    },
    { key: 'reference', label: 'Référence', type: 'text', required: true, maxLength: 40 },
    { key: 'dateReglement', label: 'Date', type: 'date', required: true },
    MONTANT('montant', 'Montant (DT)'),
    {
      key: 'modeReglement',
      label: 'Mode',
      type: 'select',
      required: true,
      options: enumOptions(MODE_REGLEMENT),
    },
  ],
  filters: [
    {
      key: 'factureId',
      label: 'Facture',
      optionsUrl: '/facturation/factures',
      optionLabel: factureLabel,
    },
  ],
};

export const AVOIRS: CrudConfig = {
  title: 'Avoirs',
  subtitle: 'Un avoir corrige une facture validée ; il ne dépasse jamais le montant encore dû.',
  endpoint: '/facturation/avoirs',
  entityLabel: 'avoir',
  writePermission: W,
  canCreate: false,
  canEdit: false,
  canDelete: false,
  columns: [
    { key: 'numero', label: 'Avoir', strong: true },
    { key: 'factureNumero', label: 'Facture' },
    { key: 'clientNom', label: 'Client' },
    { key: 'dateAvoir', label: 'Date', format: 'date' },
    { key: 'motif', label: 'Motif' },
    { key: 'montantTtc', label: 'Montant TTC', format: 'money' },
  ],
  fields: [],
  filters: [
    {
      key: 'factureId',
      label: 'Facture',
      optionsUrl: '/facturation/factures',
      optionLabel: factureLabel,
    },
  ],
};

export const PRESTATIONS: CrudConfig = {
  title: 'Prestations à facturer',
  subtitle: '« Facturer » crée un brouillon avec toutes les prestations en attente du client.',
  endpoint: '/facturation/prestations',
  entityLabel: 'prestation',
  writePermission: W,
  initialFilters: () => ({ statut: 'A_FACTURER' }),
  canEdit: (r) => r['statut'] === 'A_FACTURER',
  canDelete: (r) => r['statut'] === 'A_FACTURER',
  columns: [
    { key: 'clientNom', label: 'Client', strong: true },
    { key: 'baremeLibelle', label: 'Prestation' },
    { key: 'volNumero', label: 'Vol' },
    { key: 'datePrestation', label: 'Date', format: 'date' },
    { key: 'quantite', label: 'Qté', format: 'number' },
    { key: 'montantHt', label: 'Montant HT', format: 'money' },
    {
      key: 'statut',
      label: 'Statut',
      format: 'badge',
      labels: STATUT_PRESTATION,
      badges: STATUT_PRESTATION_BADGE,
    },
  ],
  fields: [
    CLIENT_FIELD,
    {
      key: 'baremeId',
      label: 'Barème',
      type: 'select',
      required: true,
      optionsUrl: '/facturation/baremes',
    },
    {
      key: 'volId',
      label: 'Vol',
      type: 'select',
      optionsUrl: '/vols',
      optionLabel: (v) => String(v['numeroVol']),
    },
    { key: 'datePrestation', label: 'Date', type: 'date', required: true },
    { key: 'quantite', label: 'Quantité', type: 'number', required: true, min: 0.001, step: 0.001 },
    { key: 'description', label: 'Description', type: 'text', maxLength: 200 },
  ],
  filters: [
    { key: 'statut', label: 'Statut', options: enumOptions(STATUT_PRESTATION) },
    { key: 'clientId', label: 'Client', optionsUrl: '/facturation/clients' },
  ],
  actions: [
    {
      label: 'Facturer le client',
      path: (r) => `${r.id}/facturation`,
      visible: (r) => r['statut'] === 'A_FACTURER',
      confirm:
        'Toutes les prestations en attente de ce client seront mises sur un brouillon de facture.',
      success: 'Brouillon de facture créé',
    },
  ],
};

// ===================== customers, contracts, leases =====================

export const CLIENTS: CrudConfig = {
  title: 'Clients',
  endpoint: '/facturation/clients',
  entityLabel: 'client',
  writePermission: W,
  searchPlaceholder: 'Nom ou code',
  columns: [
    { key: 'code', label: 'Code', strong: true },
    { key: 'raisonSociale', label: 'Raison sociale' },
    { key: 'typeClient', label: 'Type', labels: TYPE_CLIENT },
    { key: 'matriculeFiscal', label: 'Matricule fiscal' },
    { key: 'email', label: 'Email' },
    { key: 'actif', label: 'Actif', format: 'bool' },
  ],
  fields: [
    { key: 'code', label: 'Code', type: 'text', required: true, maxLength: 15 },
    { key: 'raisonSociale', label: 'Raison sociale', type: 'text', required: true, maxLength: 150 },
    {
      key: 'typeClient',
      label: 'Type',
      type: 'select',
      required: true,
      options: enumOptions(TYPE_CLIENT),
    },
    { key: 'matriculeFiscal', label: 'Matricule fiscal', type: 'text', maxLength: 30 },
    { key: 'email', label: 'Email', type: 'email', maxLength: 150 },
    { key: 'telephone', label: 'Téléphone', type: 'text', maxLength: 20 },
    { key: 'adresse', label: 'Adresse', type: 'text', maxLength: 250 },
    {
      key: 'compagnieId',
      label: 'Compagnie aérienne',
      type: 'select',
      optionsUrl: '/operations/compagnies',
      hint: 'Si le client est une compagnie.',
    },
    { key: 'actif', label: 'Actif', type: 'checkbox', default: true },
  ],
};

export const CONTRATS: CrudConfig = {
  title: 'Contrats commerciaux',
  endpoint: '/facturation/contrats',
  entityLabel: 'contrat',
  writePermission: W,
  columns: [
    { key: 'reference', label: 'Référence', strong: true },
    { key: 'clientNom', label: 'Client' },
    { key: 'objet', label: 'Objet' },
    { key: 'dateDebut', label: 'Début', format: 'date' },
    { key: 'dateFin', label: 'Fin', format: 'date' },
    { key: 'montantMensuel', label: 'Mensuel', format: 'money' },
    {
      key: 'statut',
      label: 'Statut',
      format: 'badge',
      labels: STATUT_CONTRAT,
      badges: STATUT_CONTRAT_BADGE,
    },
  ],
  fields: [
    { key: 'reference', label: 'Référence', type: 'text', required: true, maxLength: 20 },
    CLIENT_FIELD,
    { key: 'objet', label: 'Objet', type: 'text', required: true, maxLength: 200 },
    { key: 'dateDebut', label: 'Début', type: 'date', required: true },
    { key: 'dateFin', label: 'Fin', type: 'date' },
    MONTANT('montantMensuel', 'Montant mensuel (DT)', false),
    {
      key: 'statut',
      label: 'Statut',
      type: 'select',
      options: enumOptions(STATUT_CONTRAT),
      default: 'BROUILLON',
    },
    { key: 'conditions', label: 'Conditions', type: 'textarea', maxLength: 1000 },
  ],
};

export const BAUX: CrudConfig = {
  title: 'Baux commerciaux',
  subtitle: 'Un local n’est jamais loué deux fois sur des périodes qui se chevauchent.',
  endpoint: '/facturation/baux',
  entityLabel: 'bail',
  writePermission: W,
  columns: [
    { key: 'localCode', label: 'Local', strong: true },
    { key: 'clientNom', label: 'Locataire' },
    { key: 'contratReference', label: 'Contrat' },
    { key: 'dateDebut', label: 'Début', format: 'date' },
    { key: 'dateFin', label: 'Fin', format: 'date' },
    { key: 'loyerMensuel', label: 'Loyer', format: 'money' },
    { key: 'pourcentageCa', label: '% du CA', format: 'number' },
  ],
  fields: [
    {
      key: 'contratId',
      label: 'Contrat',
      type: 'select',
      required: true,
      optionsUrl: '/facturation/contrats',
      optionLabel: (c) => `${c['reference']} — ${c['clientNom']}`,
    },
    {
      key: 'localId',
      label: 'Local',
      type: 'select',
      required: true,
      optionsUrl: '/facturation/locaux',
    },
    { key: 'dateDebut', label: 'Début', type: 'date', required: true },
    { key: 'dateFin', label: 'Fin', type: 'date', required: true },
    MONTANT('loyerMensuel', 'Loyer mensuel (DT)'),
    MONTANT('chargesMensuelles', 'Charges mensuelles (DT)', false),
    {
      key: 'pourcentageCa',
      label: 'Redevance sur le CA (%)',
      type: 'number',
      min: 0,
      max: 100,
      step: 0.01,
    },
    MONTANT('depotGarantie', 'Dépôt de garantie (DT)', false),
  ],
};

export const LOCAUX: CrudConfig = {
  title: 'Locaux commerciaux',
  endpoint: '/facturation/locaux',
  entityLabel: 'local',
  writePermission: W,
  columns: [
    { key: 'code', label: 'Code', strong: true },
    { key: 'designation', label: 'Désignation' },
    { key: 'terminalCode', label: 'Terminal' },
    { key: 'typeLocal', label: 'Type', labels: TYPE_LOCAL },
    { key: 'surfaceM2', label: 'Surface (m²)', format: 'number' },
    {
      key: 'statut',
      label: 'Statut',
      format: 'badge',
      labels: STATUT_LOCAL,
      badges: STATUT_LOCAL_BADGE,
    },
  ],
  fields: [
    { key: 'code', label: 'Code', type: 'text', required: true, maxLength: 10 },
    { key: 'designation', label: 'Désignation', type: 'text', required: true, maxLength: 100 },
    { key: 'terminalId', label: 'Terminal', type: 'select', optionsUrl: '/operations/terminaux' },
    {
      key: 'typeLocal',
      label: 'Type',
      type: 'select',
      required: true,
      options: enumOptions(TYPE_LOCAL),
    },
    {
      key: 'surfaceM2',
      label: 'Surface (m²)',
      type: 'number',
      required: true,
      min: 0.01,
      step: 0.01,
    },
    {
      key: 'statut',
      label: 'Statut',
      type: 'select',
      options: enumOptions(STATUT_LOCAL),
      default: 'LIBRE',
    },
  ],
};

export const RAPPORTS_VENTES: CrudConfig = {
  title: 'Ventes des locataires',
  subtitle:
    'Redevance variable = chiffre d’affaires × pourcentage du bail. Un rapport par bail et par mois.',
  endpoint: '/facturation/rapports-ventes',
  entityLabel: 'rapport',
  writePermission: W,
  canEdit: (r) => !r['factureId'],
  canDelete: (r) => !r['factureId'],
  columns: [
    { key: 'bailLibelle', label: 'Bail', strong: true },
    { key: 'periode', label: 'Mois', format: 'date' },
    { key: 'chiffreAffaires', label: "Chiffre d'affaires", format: 'money' },
    { key: 'pourcentageCa', label: '%', format: 'number' },
    { key: 'redevanceCalculee', label: 'Redevance', format: 'money' },
    { key: 'factureLibelle', label: 'Facture' },
  ],
  fields: [
    {
      key: 'bailId',
      label: 'Bail',
      type: 'select',
      required: true,
      optionsUrl: '/facturation/baux',
    },
    { key: 'periode', label: 'Mois (un jour du mois)', type: 'date', required: true },
    MONTANT('chiffreAffaires', "Chiffre d'affaires (DT)"),
    { key: 'dateDeclaration', label: 'Date de déclaration', type: 'date' },
  ],
  actions: [
    {
      label: 'Facturer',
      path: (r) => `${r.id}/facturation`,
      visible: (r) => !r['factureId'],
      confirm: 'Un brouillon de facture sera créé avec la redevance variable.',
      success: 'Brouillon de facture créé',
    },
  ],
};

export const BAREMES: CrudConfig = {
  title: 'Barèmes tarifaires',
  endpoint: '/facturation/baremes',
  entityLabel: 'barème',
  writePermission: W,
  columns: [
    { key: 'code', label: 'Code', strong: true },
    { key: 'libelle', label: 'Libellé' },
    { key: 'categorie', label: 'Catégorie', labels: CATEGORIE_BAREME },
    { key: 'unite', label: 'Unité', labels: UNITE },
    { key: 'prixUnitaire', label: 'Prix', format: 'money' },
    { key: 'tauxTva', label: 'TVA %', format: 'number' },
    { key: 'actif', label: 'Actif', format: 'bool' },
  ],
  fields: [
    { key: 'code', label: 'Code', type: 'text', required: true, maxLength: 20 },
    { key: 'libelle', label: 'Libellé', type: 'text', required: true, maxLength: 150 },
    {
      key: 'categorie',
      label: 'Catégorie',
      type: 'select',
      required: true,
      options: enumOptions(CATEGORIE_BAREME),
    },
    { key: 'unite', label: 'Unité', type: 'select', required: true, options: enumOptions(UNITE) },
    MONTANT('prixUnitaire', 'Prix unitaire (DT)'),
    { ...TVA_FIELD, required: true },
    { key: 'actif', label: 'Actif', type: 'checkbox', default: true },
  ],
};

// ===================== budgets =====================

export const BUDGETS: CrudConfig = {
  title: 'Budgets des départements',
  subtitle:
    'Un budget par département et par année ; les lignes ne dépassent jamais le montant alloué.',
  endpoint: '/facturation/budgets',
  entityLabel: 'budget',
  writePermission: W,
  columns: [
    { key: 'departementNom', label: 'Département', strong: true },
    { key: 'annee', label: 'Année' },
    { key: 'montantAlloue', label: 'Alloué', format: 'money' },
    { key: 'montantPrevu', label: 'Réparti', format: 'money' },
    { key: 'montantDepense', label: 'Dépensé', format: 'money' },
    { key: 'tauxConsommation', label: 'Consommé %', format: 'number' },
    {
      key: 'statut',
      label: 'Statut',
      format: 'badge',
      labels: STATUT_BUDGET,
      badges: STATUT_BUDGET_BADGE,
    },
  ],
  fields: [
    {
      key: 'departementId',
      label: 'Département',
      type: 'select',
      required: true,
      optionsUrl: '/facturation/departements',
    },
    { key: 'annee', label: 'Année', type: 'number', required: true, min: 2000, max: 2100 },
    MONTANT('montantAlloue', 'Montant alloué (DT)'),
    {
      key: 'statut',
      label: 'Statut',
      type: 'select',
      options: enumOptions(STATUT_BUDGET),
      default: 'PREVISIONNEL',
    },
  ],
  links: [
    {
      label: 'Lignes',
      route: () => '/facturation/budgets/lignes',
      queryParams: (r) => ({ budgetId: r.id }),
    },
  ],
};

export const LIGNES_BUDGET: CrudConfig = {
  title: 'Lignes de budget',
  endpoint: '/facturation/lignes-budget',
  entityLabel: 'ligne',
  writePermission: W,
  columns: [
    { key: 'budgetLibelle', label: 'Budget', strong: true },
    { key: 'categorie', label: 'Catégorie', labels: CATEGORIE_BUDGET },
    { key: 'libelle', label: 'Libellé' },
    { key: 'montantPrevu', label: 'Prévu', format: 'money' },
    { key: 'montantDepense', label: 'Dépensé', format: 'money' },
    { key: 'reste', label: 'Reste', format: 'money' },
  ],
  fields: [
    {
      key: 'budgetId',
      label: 'Budget',
      type: 'select',
      required: true,
      optionsUrl: '/facturation/budgets',
    },
    {
      key: 'categorie',
      label: 'Catégorie',
      type: 'select',
      required: true,
      options: enumOptions(CATEGORIE_BUDGET),
    },
    { key: 'libelle', label: 'Libellé', type: 'text', required: true, maxLength: 150 },
    MONTANT('montantPrevu', 'Montant prévu (DT)'),
  ],
  filters: [{ key: 'budgetId', label: 'Budget', optionsUrl: '/facturation/budgets' }],
  links: [
    {
      label: 'Dépenses',
      route: () => '/facturation/budgets/depenses',
      queryParams: (r) => ({ ligneBudgetId: r.id }),
    },
  ],
};

export const DEPENSES: CrudConfig = {
  title: 'Dépenses opérationnelles',
  subtitle: 'Une dépense ne dépasse jamais ce qui reste sur sa ligne de budget.',
  endpoint: '/facturation/depenses',
  entityLabel: 'dépense',
  writePermission: W,
  searchPlaceholder: 'Libellé, fournisseur…',
  columns: [
    { key: 'libelle', label: 'Dépense', strong: true },
    { key: 'departementNom', label: 'Département' },
    { key: 'ligneLibelle', label: 'Ligne' },
    { key: 'dateDepense', label: 'Date', format: 'date' },
    { key: 'fournisseur', label: 'Fournisseur' },
    { key: 'montant', label: 'Montant', format: 'money' },
    { key: 'statut', label: 'Statut', labels: STATUT_DEPENSE },
  ],
  fields: [
    {
      key: 'ligneBudgetId',
      label: 'Ligne de budget',
      type: 'select',
      required: true,
      optionsUrl: '/facturation/lignes-budget',
      optionLabel: (l) => String(l['libelleComplet']),
    },
    { key: 'dateDepense', label: 'Date', type: 'date', required: true },
    { key: 'libelle', label: 'Libellé', type: 'text', required: true, maxLength: 200 },
    MONTANT('montant', 'Montant (DT)'),
    { key: 'fournisseur', label: 'Fournisseur', type: 'text', maxLength: 150 },
    { key: 'referencePiece', label: 'Pièce', type: 'text', maxLength: 40 },
    {
      key: 'statut',
      label: 'Statut',
      type: 'select',
      options: enumOptions(STATUT_DEPENSE),
      default: 'ENGAGEE',
    },
  ],
  filters: [
    {
      key: 'ligneBudgetId',
      label: 'Ligne',
      optionsUrl: '/facturation/lignes-budget',
      optionLabel: (l) => String(l['libelleComplet']),
    },
  ],
};
