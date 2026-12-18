import { UtilisateurConnecte } from '../../core/auth/auth.model';
import { isSuperAdmin } from '../../core/auth/auth.service';
import { CrudConfig, enumOptions, Row } from '../../shared/crud/crud.model';

/**
 * Screens of the "RH et administration" module:
 *  - human resources (/api/rh, RH_GERER to write);
 *  - user accounts and roles (/api/admin, UTILISATEURS_GERER);
 *  - logs of actions and badge reads (/api/admin/journal, JOURNAL_LIRE, read only).
 */

const W_RH = 'RH_GERER' as const;
const W_ADMIN = 'UTILISATEURS_GERER' as const;

const STATUT_EMPLOYE = { ACTIF: 'Actif', SUSPENDU: 'Suspendu', SORTI: 'Sorti' };
const STATUT_EMPLOYE_BADGE = {
  ACTIF: 'badge-success',
  SUSPENDU: 'badge-warning',
  SORTI: 'badge-neutral',
};
const NIVEAU_POSTE = { EXECUTION: 'Exécution', MAITRISE: 'Maîtrise', CADRE: 'Cadre' };
const TYPE_CONTRAT = { CDI: 'CDI', CDD: 'CDD', STAGE: 'Stage', INTERIM: 'Intérim' };
const CATEGORIE = {
  TECHNIQUE: 'Technique',
  SURETE: 'Sûreté',
  LANGUE: 'Langue',
  MANAGEMENT: 'Management',
  HABILITATION: 'Habilitation',
};
const NIVEAU = { DEBUTANT: 'Débutant', CONFIRME: 'Confirmé', EXPERT: 'Expert' };
const STATUT_INSCRIPTION = {
  INSCRIT: 'Inscrit',
  SUIVIE: 'Suivie',
  VALIDEE: 'Validée',
  ABSENT: 'Absent',
};
const STATUT_INSCRIPTION_BADGE = {
  INSCRIT: 'badge-info',
  SUIVIE: 'badge-neutral',
  VALIDEE: 'badge-success',
  ABSENT: 'badge-danger',
};
const STATUT_PLANNING = { BROUILLON: 'Brouillon', PUBLIE: 'Publié' };
const TYPE_CONGE = {
  ANNUEL: 'Annuel',
  MALADIE: 'Maladie',
  SANS_SOLDE: 'Sans solde',
  EXCEPTIONNEL: 'Exceptionnel',
};
const STATUT_CONGE = {
  EN_ATTENTE: 'En attente',
  APPROUVEE: 'Approuvée',
  REFUSEE: 'Refusée',
  ANNULEE: 'Annulée',
};
const STATUT_CONGE_BADGE = {
  EN_ATTENTE: 'badge-warning',
  APPROUVEE: 'badge-success',
  REFUSEE: 'badge-danger',
  ANNULEE: 'badge-neutral',
};
const NIVEAU_ZONE = { PUBLIC: 'Public', RESTREINT: 'Restreinte', CRITIQUE: 'Critique' };
const NIVEAU_ZONE_BADGE = {
  PUBLIC: 'badge-neutral',
  RESTREINT: 'badge-warning',
  CRITIQUE: 'badge-danger',
};
const STATUT_BADGE = { ACTIF: 'Actif', SUSPENDU: 'Suspendu', PERDU: 'Perdu', EXPIRE: 'Expiré' };
const STATUT_BADGE_BADGE = {
  ACTIF: 'badge-success',
  SUSPENDU: 'badge-warning',
  PERDU: 'badge-danger',
  EXPIRE: 'badge-neutral',
};
const SENS = { ENTREE: 'Entrée', SORTIE: 'Sortie' };
const RESULTAT = { AUTORISE: 'Autorisé', REFUSE: 'Refusé' };
const RESULTAT_BADGE = { AUTORISE: 'badge-success', REFUSE: 'badge-danger' };
const METHODE = {
  POST: 'Création / action',
  PUT: 'Modification',
  DELETE: 'Suppression',
  SECURITE: 'Sécurité (comptes)',
};
const METHODE_BADGE = {
  POST: 'badge-info',
  PUT: 'badge-warning',
  DELETE: 'badge-danger',
  SECURITE: 'badge-neutral',
};

const employeLabel = (e: Row) => `${e['nomComplet']} (${e['matricule']})`;
const EMPLOYE_FIELD = {
  key: 'employeId',
  label: 'Employé',
  type: 'select' as const,
  required: true,
  optionsUrl: '/rh/employes',
  optionLabel: employeLabel,
};
const EMPLOYE_FILTER = {
  key: 'employeId',
  label: 'Employé',
  type: 'select' as const,
  optionsUrl: '/rh/employes',
  optionLabel: employeLabel,
};

function aujourdhui(): string {
  const now = new Date();
  const local = new Date(now.getTime() - now.getTimezoneOffset() * 60000);
  return local.toISOString().slice(0, 10);
}

// ===================== organisation =====================

export const EMPLOYES: CrudConfig = {
  title: 'Employés',
  subtitle: 'Un employé sort de l’effectif avec le statut « Sorti » : son badge actif est suspendu.',
  endpoint: '/rh/employes',
  entityLabel: 'employé',
  writePermission: W_RH,
  dashboardEndpoint: '/rh/tableau-de-bord',
  searchPlaceholder: 'Nom, matricule, poste…',
  columns: [
    { key: 'matricule', label: 'Matricule', strong: true },
    { key: 'nomComplet', label: 'Nom' },
    { key: 'departementNom', label: 'Département' },
    { key: 'posteIntitule', label: 'Poste' },
    { key: 'dateEmbauche', label: 'Embauche', format: 'date' },
    { key: 'soldeConges', label: 'Solde congés', format: 'number' },
    { key: 'utilisateurEmail', label: 'Compte' },
    {
      key: 'statut',
      label: 'Statut',
      format: 'badge',
      labels: STATUT_EMPLOYE,
      badges: STATUT_EMPLOYE_BADGE,
    },
  ],
  filters: [
    { key: 'statut', label: 'Statut', options: enumOptions(STATUT_EMPLOYE) },
    { key: 'departementId', label: 'Département', optionsUrl: '/rh/departements' },
  ],
  fields: [
    {
      key: 'matricule',
      label: 'Matricule',
      type: 'text',
      required: true,
      maxLength: 20,
      readonlyOnEdit: true,
      pattern: /^E-[0-9]{4}$/,
      patternMessage: 'Format : E-0001.',
    },
    { key: 'nom', label: 'Nom', type: 'text', required: true, maxLength: 100 },
    { key: 'prenom', label: 'Prénom', type: 'text', required: true, maxLength: 100 },
    { key: 'email', label: 'Email', type: 'email', required: true, maxLength: 150 },
    { key: 'telephone', label: 'Téléphone', type: 'text', maxLength: 30 },
    { key: 'dateNaissance', label: 'Date de naissance', type: 'date' },
    { key: 'dateEmbauche', label: 'Date d’embauche', type: 'date', required: true },
    {
      key: 'departementId',
      label: 'Département',
      type: 'select',
      required: true,
      optionsUrl: '/rh/departements',
    },
    {
      key: 'posteId',
      label: 'Poste',
      type: 'select',
      required: true,
      optionsUrl: '/rh/postes',
      optionLabel: (p) => `${p['intitule']} — ${p['departementNom']}`,
      hint: 'Le poste doit appartenir au département choisi.',
    },
    {
      key: 'utilisateurId',
      label: 'Compte de connexion',
      type: 'select',
      optionsUrl: '/admin/utilisateurs',
      optionLabel: (u) => String(u['email']),
      hint: 'Facultatif (liste visible par les administrateurs).',
    },
    {
      key: 'statut',
      label: 'Statut',
      type: 'select',
      required: true,
      default: 'ACTIF',
      options: enumOptions(STATUT_EMPLOYE),
    },
  ],
};

export const CONTRATS: CrudConfig = {
  title: 'Contrats',
  subtitle: 'Deux contrats d’un employé ne se chevauchent pas ; seul un CDI peut être sans date de fin.',
  endpoint: '/rh/contrats',
  entityLabel: 'contrat',
  writePermission: W_RH,
  columns: [
    { key: 'employeNom', label: 'Employé', strong: true },
    { key: 'typeContrat', label: 'Type', labels: TYPE_CONTRAT },
    { key: 'dateDebut', label: 'Début', format: 'date' },
    { key: 'dateFin', label: 'Fin', format: 'date' },
    { key: 'salaireMensuel', label: 'Salaire mensuel', format: 'money' },
    { key: 'enCours', label: 'En cours', format: 'bool' },
  ],
  filters: [EMPLOYE_FILTER],
  fields: [
    EMPLOYE_FIELD,
    {
      key: 'typeContrat',
      label: 'Type',
      type: 'select',
      required: true,
      options: enumOptions(TYPE_CONTRAT),
    },
    { key: 'dateDebut', label: 'Début', type: 'date', required: true },
    { key: 'dateFin', label: 'Fin', type: 'date', hint: 'Vide pour un CDI.' },
    {
      key: 'salaireMensuel',
      label: 'Salaire mensuel (TND)',
      type: 'number',
      required: true,
      min: 0,
      step: 0.01,
    },
  ],
};

export const DEPARTEMENTS: CrudConfig = {
  title: 'Départements',
  endpoint: '/rh/departements',
  entityLabel: 'département',
  writePermission: W_RH,
  columns: [
    { key: 'code', label: 'Code', strong: true },
    { key: 'nom', label: 'Nom' },
    { key: 'description', label: 'Description' },
    { key: 'effectif', label: 'Effectif', format: 'number' },
  ],
  fields: [
    { key: 'code', label: 'Code', type: 'text', required: true, maxLength: 20 },
    { key: 'nom', label: 'Nom', type: 'text', required: true, maxLength: 100 },
    { key: 'description', label: 'Description', type: 'textarea', maxLength: 300 },
  ],
};

export const POSTES: CrudConfig = {
  title: 'Postes',
  endpoint: '/rh/postes',
  entityLabel: 'poste',
  writePermission: W_RH,
  columns: [
    { key: 'code', label: 'Code', strong: true },
    { key: 'intitule', label: 'Intitulé' },
    { key: 'departementNom', label: 'Département' },
    { key: 'niveau', label: 'Niveau', labels: NIVEAU_POSTE },
    { key: 'salaireMin', label: 'Salaire min', format: 'money' },
    { key: 'salaireMax', label: 'Salaire max', format: 'money' },
  ],
  fields: [
    { key: 'code', label: 'Code', type: 'text', required: true, maxLength: 20 },
    { key: 'intitule', label: 'Intitulé', type: 'text', required: true, maxLength: 120 },
    {
      key: 'departementId',
      label: 'Département',
      type: 'select',
      required: true,
      optionsUrl: '/rh/departements',
    },
    {
      key: 'niveau',
      label: 'Niveau',
      type: 'select',
      required: true,
      options: enumOptions(NIVEAU_POSTE),
    },
    { key: 'salaireMin', label: 'Salaire min', type: 'number', min: 0, step: 0.01 },
    { key: 'salaireMax', label: 'Salaire max', type: 'number', min: 0, step: 0.01 },
  ],
};

// ===================== skills and training =====================

export const COMPETENCES_EMPLOYES: CrudConfig = {
  title: 'Compétences et habilitations',
  subtitle: 'La date d’expiration est calculée à partir de la durée de validité de la compétence.',
  endpoint: '/rh/competences-employes',
  entityLabel: 'compétence d’employé',
  writePermission: W_RH,
  columns: [
    { key: 'employeNom', label: 'Employé', strong: true },
    { key: 'competenceLibelle', label: 'Compétence' },
    { key: 'categorie', label: 'Catégorie', labels: CATEGORIE },
    { key: 'niveau', label: 'Niveau', labels: NIVEAU },
    { key: 'dateObtention', label: 'Obtention', format: 'date' },
    { key: 'dateExpiration', label: 'Expiration', format: 'date' },
    { key: 'valide', label: 'Valide', format: 'bool' },
  ],
  filters: [
    EMPLOYE_FILTER,
    {
      key: 'expirant',
      label: 'Échéance',
      options: [{ value: 'true', label: 'Expirées ou sous 30 jours' }],
    },
  ],
  fields: [
    EMPLOYE_FIELD,
    {
      key: 'competenceId',
      label: 'Compétence',
      type: 'select',
      required: true,
      optionsUrl: '/rh/competences',
    },
    { key: 'niveau', label: 'Niveau', type: 'select', required: true, options: enumOptions(NIVEAU) },
    { key: 'dateObtention', label: 'Date d’obtention', type: 'date', required: true },
  ],
};

export const COMPETENCES: CrudConfig = {
  title: 'Référentiel des compétences',
  endpoint: '/rh/competences',
  entityLabel: 'compétence',
  writePermission: W_RH,
  columns: [
    { key: 'code', label: 'Code', strong: true },
    { key: 'libelle', label: 'Libellé' },
    { key: 'categorie', label: 'Catégorie', labels: CATEGORIE },
    { key: 'validiteMois', label: 'Validité (mois)', format: 'number' },
  ],
  fields: [
    { key: 'code', label: 'Code', type: 'text', required: true, maxLength: 30 },
    { key: 'libelle', label: 'Libellé', type: 'text', required: true, maxLength: 150 },
    {
      key: 'categorie',
      label: 'Catégorie',
      type: 'select',
      required: true,
      options: enumOptions(CATEGORIE),
    },
    {
      key: 'validiteMois',
      label: 'Validité (mois)',
      type: 'number',
      min: 1,
      hint: 'Vide = pas d’expiration.',
    },
  ],
};

export const FORMATIONS: CrudConfig = {
  title: 'Formations',
  endpoint: '/rh/formations',
  entityLabel: 'formation',
  writePermission: W_RH,
  columns: [
    { key: 'code', label: 'Code', strong: true },
    { key: 'intitule', label: 'Intitulé' },
    { key: 'competenceLibelle', label: 'Compétence délivrée' },
    { key: 'dateDebut', label: 'Début', format: 'date' },
    { key: 'dateFin', label: 'Fin', format: 'date' },
    { key: 'places', label: 'Inscrits', value: (r) => `${r['inscrits']} / ${r['placesMax']}` },
  ],
  links: [
    {
      label: 'Inscriptions',
      route: () => '/rh/formations/inscriptions',
      queryParams: (r) => ({ formationId: r.id }),
    },
  ],
  fields: [
    { key: 'code', label: 'Code', type: 'text', required: true, maxLength: 30 },
    { key: 'intitule', label: 'Intitulé', type: 'text', required: true, maxLength: 150 },
    { key: 'organisme', label: 'Organisme', type: 'text', maxLength: 150 },
    { key: 'competenceId', label: 'Compétence délivrée', type: 'select', optionsUrl: '/rh/competences' },
    { key: 'dureeHeures', label: 'Durée (heures)', type: 'number', required: true, min: 1 },
    { key: 'dateDebut', label: 'Début', type: 'date', required: true },
    { key: 'dateFin', label: 'Fin', type: 'date', required: true },
    { key: 'placesMax', label: 'Places', type: 'number', required: true, min: 1 },
  ],
};

export const INSCRIPTIONS: CrudConfig = {
  title: 'Inscriptions',
  subtitle: 'Une inscription validée après la fin de la formation donne la compétence à l’employé.',
  endpoint: '/rh/inscriptions',
  entityLabel: 'inscription',
  writePermission: W_RH,
  canEdit: false,
  canDelete: (r) => r['statut'] === 'INSCRIT',
  columns: [
    { key: 'formationIntitule', label: 'Formation', strong: true },
    { key: 'employeNom', label: 'Employé' },
    {
      key: 'statut',
      label: 'Statut',
      format: 'badge',
      labels: STATUT_INSCRIPTION,
      badges: STATUT_INSCRIPTION_BADGE,
    },
  ],
  filters: [{ key: 'formationId', label: 'Formation', optionsUrl: '/rh/formations' }],
  fields: [
    {
      key: 'formationId',
      label: 'Formation',
      type: 'select',
      required: true,
      optionsUrl: '/rh/formations',
      optionLabel: (f) => String(f['intitule']),
    },
    EMPLOYE_FIELD,
  ],
  actions: [
    {
      label: 'Statut',
      path: (r) => `${r.id}/statut`,
      visible: (r) => r['statut'] !== 'VALIDEE',
      fields: [
        {
          key: 'statut',
          label: 'Nouveau statut',
          type: 'select',
          required: true,
          options: enumOptions(STATUT_INSCRIPTION),
        },
      ],
      success: 'Inscription mise à jour',
    },
  ],
};

// ===================== time: schedules, time clock, leave =====================

export const PLANNINGS: CrudConfig = {
  title: 'Plannings',
  endpoint: '/rh/plannings',
  entityLabel: 'planning',
  writePermission: W_RH,
  columns: [
    { key: 'libelle', label: 'Planning', strong: true },
    { key: 'departementNom', label: 'Département' },
    { key: 'dateDebut', label: 'Début', format: 'date' },
    { key: 'dateFin', label: 'Fin', format: 'date' },
    { key: 'statut', label: 'Statut', labels: STATUT_PLANNING },
  ],
  links: [
    {
      label: 'Postes',
      route: () => '/rh/plannings/affectations',
      queryParams: (r) => ({ planningId: r.id }),
    },
  ],
  fields: [
    {
      key: 'departementId',
      label: 'Département',
      type: 'select',
      required: true,
      optionsUrl: '/rh/departements',
    },
    { key: 'libelle', label: 'Libellé', type: 'text', required: true, maxLength: 150 },
    { key: 'dateDebut', label: 'Début', type: 'date', required: true },
    { key: 'dateFin', label: 'Fin', type: 'date', required: true, hint: 'Deux mois au plus.' },
    {
      key: 'statut',
      label: 'Statut',
      type: 'select',
      required: true,
      default: 'BROUILLON',
      options: enumOptions(STATUT_PLANNING),
    },
  ],
};

export const AFFECTATIONS: CrudConfig = {
  title: 'Postes de travail',
  subtitle: '12 heures au plus, sans chevauchement, jamais pendant un congé approuvé.',
  endpoint: '/rh/affectations',
  entityLabel: 'poste',
  writePermission: W_RH,
  columns: [
    { key: 'dateJour', label: 'Jour', format: 'date', strong: true },
    { key: 'employeNom', label: 'Employé' },
    { key: 'heureDebut', label: 'Début', format: 'time' },
    { key: 'heureFin', label: 'Fin', format: 'time' },
    { key: 'posteTravail', label: 'Poste' },
    { key: 'planningLibelle', label: 'Planning' },
  ],
  filters: [
    { key: 'planningId', label: 'Planning', optionsUrl: '/rh/plannings' },
    EMPLOYE_FILTER,
    { key: 'date', label: 'Jour', type: 'date' },
  ],
  fields: [
    {
      key: 'planningId',
      label: 'Planning',
      type: 'select',
      required: true,
      optionsUrl: '/rh/plannings',
    },
    EMPLOYE_FIELD,
    { key: 'dateJour', label: 'Jour', type: 'date', required: true },
    { key: 'heureDebut', label: 'Début', type: 'time', required: true },
    { key: 'heureFin', label: 'Fin', type: 'time', required: true },
    { key: 'posteTravail', label: 'Poste', type: 'text', maxLength: 100 },
  ],
};

export const POINTAGES: CrudConfig = {
  title: 'Pointages',
  subtitle: 'Le retard est calculé à partir du premier poste du jour de l’employé.',
  endpoint: '/rh/pointages',
  entityLabel: 'pointage',
  writePermission: W_RH,
  initialFilters: () => ({ date: aujourdhui() }),
  canEdit: false,
  canDelete: false,
  columns: [
    { key: 'employeNom', label: 'Employé', strong: true },
    { key: 'dateJour', label: 'Jour', format: 'date' },
    { key: 'heureEntree', label: 'Entrée', format: 'datetime' },
    { key: 'heureSortie', label: 'Sortie', format: 'datetime' },
    { key: 'retardMinutes', label: 'Retard (min)', format: 'number' },
    { key: 'present', label: 'Présent', format: 'bool' },
  ],
  filters: [
    { key: 'date', label: 'Jour', type: 'date' },
    EMPLOYE_FILTER,
    { key: 'presents', label: 'Présence', options: [{ value: 'true', label: 'Encore présents' }] },
  ],
  fields: [
    EMPLOYE_FIELD,
    { key: 'heureEntree', label: 'Heure d’entrée', type: 'datetime', hint: 'Vide = maintenant.' },
  ],
  actions: [
    {
      label: 'Sortie',
      icon: 'door-open',
      path: (r) => `${r.id}/sortie`,
      visible: (r) => !r['heureSortie'],
      fields: [
        { key: 'heureSortie', label: 'Heure de sortie', type: 'datetime', hint: 'Vide = maintenant.' },
      ],
      success: 'Sortie enregistrée',
    },
  ],
};

export const CONGES: CrudConfig = {
  title: 'Demandes de congé',
  subtitle:
    'Jours ouvrés du lundi au vendredi ; un congé annuel approuvé est déduit du solde de l’employé.',
  endpoint: '/rh/conges',
  entityLabel: 'demande de congé',
  writePermission: W_RH,
  canEdit: (r) => r['statut'] === 'EN_ATTENTE',
  canDelete: (r) => r['statut'] === 'EN_ATTENTE',
  columns: [
    { key: 'employeNom', label: 'Employé', strong: true },
    { key: 'typeConge', label: 'Type', labels: TYPE_CONGE },
    { key: 'dateDebut', label: 'Du', format: 'date' },
    { key: 'dateFin', label: 'Au', format: 'date' },
    { key: 'nombreJours', label: 'Jours', format: 'number' },
    { key: 'soldeEmploye', label: 'Solde', format: 'number' },
    {
      key: 'statut',
      label: 'Statut',
      format: 'badge',
      labels: STATUT_CONGE,
      badges: STATUT_CONGE_BADGE,
    },
  ],
  filters: [{ key: 'statut', label: 'Statut', options: enumOptions(STATUT_CONGE) }, EMPLOYE_FILTER],
  fields: [
    EMPLOYE_FIELD,
    {
      key: 'typeConge',
      label: 'Type',
      type: 'select',
      required: true,
      options: enumOptions(TYPE_CONGE),
    },
    { key: 'dateDebut', label: 'Du', type: 'date', required: true },
    { key: 'dateFin', label: 'Au', type: 'date', required: true },
    { key: 'motif', label: 'Motif', type: 'textarea', maxLength: 300 },
  ],
  actions: [
    {
      label: 'Décider',
      icon: 'check',
      path: (r) => `${r.id}/decision`,
      visible: (r) => r['statut'] === 'EN_ATTENTE',
      fields: [
        {
          key: 'decision',
          label: 'Décision',
          type: 'select',
          required: true,
          options: [
            { value: 'APPROUVEE', label: 'Approuver' },
            { value: 'REFUSEE', label: 'Refuser' },
          ],
        },
        {
          key: 'commentaire',
          label: 'Commentaire',
          type: 'text',
          maxLength: 300,
          hint: 'Obligatoire pour un refus.',
        },
      ],
      success: 'Décision enregistrée',
    },
    {
      label: 'Annuler',
      path: (r) => `${r.id}/annulation`,
      visible: (r) => ['EN_ATTENTE', 'APPROUVEE'].includes(String(r['statut'])),
      confirm: 'Annuler ce congé ? Un congé annuel approuvé est recrédité.',
      danger: true,
      success: 'Congé annulé',
    },
  ],
};

export const DECISIONS_CONGES: CrudConfig = {
  title: 'Historique des décisions',
  endpoint: '/rh/decisions-conges',
  entityLabel: 'décision',
  canCreate: false,
  canEdit: false,
  canDelete: false,
  columns: [
    { key: 'dateDecision', label: 'Date', format: 'datetime', strong: true },
    { key: 'employeNom', label: 'Employé' },
    { key: 'typeConge', label: 'Type', labels: TYPE_CONGE },
    { key: 'periode', label: 'Période', value: (r) => `${r['dateDebut']} → ${r['dateFin']}` },
    {
      key: 'decision',
      label: 'Décision',
      format: 'badge',
      labels: STATUT_CONGE,
      badges: STATUT_CONGE_BADGE,
    },
    { key: 'commentaire', label: 'Commentaire' },
    { key: 'decideur', label: 'Par' },
  ],
  fields: [],
};

// ===================== security: zones, badges, access =====================

export const BADGES: CrudConfig = {
  title: 'Badges d’accès',
  subtitle: 'Numéro généré ; un seul badge actif par employé.',
  endpoint: '/rh/badges',
  entityLabel: 'badge',
  writePermission: W_RH,
  searchPlaceholder: 'Numéro, employé…',
  columns: [
    { key: 'numero', label: 'Numéro', strong: true },
    { key: 'employeNom', label: 'Employé' },
    { key: 'dateEmission', label: 'Émis le', format: 'date' },
    { key: 'dateExpiration', label: 'Expire le', format: 'date' },
    {
      key: 'statut',
      label: 'Statut',
      format: 'badge',
      labels: STATUT_BADGE,
      badges: STATUT_BADGE_BADGE,
    },
  ],
  links: [
    {
      label: 'Zones',
      route: () => '/rh/acces/autorisations',
      queryParams: (r) => ({ badgeId: r.id }),
    },
  ],
  fields: [
    EMPLOYE_FIELD,
    { key: 'dateEmission', label: 'Émission', type: 'date', required: true, default: aujourdhui() },
    { key: 'dateExpiration', label: 'Expiration', type: 'date', required: true },
    {
      key: 'statut',
      label: 'Statut',
      type: 'select',
      required: true,
      default: 'ACTIF',
      options: enumOptions(STATUT_BADGE),
    },
  ],
};

export const AUTORISATIONS: CrudConfig = {
  title: 'Autorisations de zone',
  subtitle: 'Une zone critique exige une habilitation sûreté valide.',
  endpoint: '/rh/autorisations',
  entityLabel: 'autorisation',
  writePermission: W_RH,
  columns: [
    { key: 'badgeNumero', label: 'Badge', strong: true },
    { key: 'employeNom', label: 'Employé' },
    { key: 'zoneNom', label: 'Zone' },
    {
      key: 'niveauSurete',
      label: 'Niveau',
      format: 'badge',
      labels: NIVEAU_ZONE,
      badges: NIVEAU_ZONE_BADGE,
    },
    { key: 'dateDebut', label: 'Depuis', format: 'date' },
    { key: 'dateFin', label: 'Jusqu’au', format: 'date' },
  ],
  filters: [
    {
      key: 'badgeId',
      label: 'Badge',
      optionsUrl: '/rh/badges',
      optionLabel: (b) => `${b['numero']} — ${b['employeNom']}`,
    },
  ],
  fields: [
    {
      key: 'badgeId',
      label: 'Badge',
      type: 'select',
      required: true,
      optionsUrl: '/rh/badges',
      optionLabel: (b) => `${b['numero']} — ${b['employeNom']}`,
    },
    {
      key: 'zoneId',
      label: 'Zone',
      type: 'select',
      required: true,
      optionsUrl: '/rh/zones',
      optionLabel: (z) => `${z['nom']} (${NIVEAU_ZONE[z['niveauSurete'] as keyof typeof NIVEAU_ZONE]})`,
    },
    { key: 'dateDebut', label: 'Depuis', type: 'date', required: true, default: aujourdhui() },
    { key: 'dateFin', label: 'Jusqu’au', type: 'date', hint: 'Vide = jusqu’à l’expiration du badge.' },
  ],
};

export const ZONES: CrudConfig = {
  title: 'Zones de l’aéroport',
  endpoint: '/rh/zones',
  entityLabel: 'zone',
  writePermission: W_RH,
  columns: [
    { key: 'code', label: 'Code', strong: true },
    { key: 'nom', label: 'Nom' },
    {
      key: 'niveauSurete',
      label: 'Niveau de sûreté',
      format: 'badge',
      labels: NIVEAU_ZONE,
      badges: NIVEAU_ZONE_BADGE,
    },
    { key: 'terminalCode', label: 'Terminal' },
  ],
  fields: [
    { key: 'code', label: 'Code', type: 'text', required: true, maxLength: 20 },
    { key: 'nom', label: 'Nom', type: 'text', required: true, maxLength: 120 },
    {
      key: 'niveauSurete',
      label: 'Niveau de sûreté',
      type: 'select',
      required: true,
      options: enumOptions(NIVEAU_ZONE),
    },
    { key: 'terminalId', label: 'Terminal', type: 'select', optionsUrl: '/operations/terminaux' },
  ],
};

export const CONTROLE_ACCES: CrudConfig = {
  title: 'Lecteur de badge',
  subtitle: 'Simulation d’une porte : chaque passage est enregistré, autorisé ou refusé.',
  endpoint: '/rh/acces/controle',
  entityLabel: 'passage',
  writePermission: W_RH,
  canEdit: false,
  canDelete: false,
  columns: [
    { key: 'dateHeure', label: 'Date', format: 'datetime', strong: true },
    { key: 'numeroBadge', label: 'Badge' },
    { key: 'employeNom', label: 'Employé' },
    { key: 'zoneNom', label: 'Zone' },
    { key: 'sens', label: 'Sens', labels: SENS },
    {
      key: 'resultat',
      label: 'Résultat',
      format: 'badge',
      labels: RESULTAT,
      badges: RESULTAT_BADGE,
    },
    { key: 'motifRefus', label: 'Motif du refus' },
  ],
  filters: [{ key: 'resultat', label: 'Résultat', options: enumOptions(RESULTAT) }],
  fields: [
    { key: 'numeroBadge', label: 'Numéro de badge', type: 'text', required: true, maxLength: 20 },
    {
      key: 'zoneId',
      label: 'Zone',
      type: 'select',
      required: true,
      optionsUrl: '/rh/zones',
      optionLabel: (z) => `${z['nom']} (${z['code']})`,
    },
    {
      key: 'sens',
      label: 'Sens',
      type: 'select',
      required: true,
      default: 'ENTREE',
      options: enumOptions(SENS),
    },
  ],
};

// ===================== administration =====================

/**
 * Who may manage an account (display only: the backend refuses anyway, 403 / 409).
 * An ADMIN manages the other accounts; only the super administrator manages the ADMIN accounts.
 */
const gereCompte = (row: Row, user: UtilisateurConnecte | null): boolean =>
  !row['administrateur'] || isSuperAdmin(user);
const estMoi = (row: Row, user: UtilisateurConnecte | null): boolean => row.id === user?.id;

export const UTILISATEURS: CrudConfig = {
  title: 'Comptes utilisateurs',
  subtitle:
    'Le mot de passe est chiffré (BCrypt) et n’est jamais affiché. Seul le super administrateur ' +
    'gère les comptes administrateurs.',
  endpoint: '/admin/utilisateurs',
  entityLabel: 'compte',
  writePermission: W_ADMIN,
  searchPlaceholder: 'Nom, email…',
  canEdit: gereCompte,
  // Never on the super administrator nor on one's own account.
  canDelete: (row, user) => !row['superAdmin'] && !estMoi(row, user) && gereCompte(row, user),
  columns: [
    { key: 'email', label: 'Email', strong: true },
    {
      key: 'superAdmin',
      label: 'Statut',
      format: 'badge',
      value: (r) => (r['superAdmin'] ? 'SUPER_ADMIN' : r['administrateur'] ? 'ADMIN' : ''),
      labels: { SUPER_ADMIN: 'Super administrateur', ADMIN: 'Administrateur' },
      badges: { SUPER_ADMIN: 'badge-danger', ADMIN: 'badge-info' },
    },
    { key: 'nomComplet', label: 'Nom' },
    { key: 'roles', label: 'Rôles', value: (r) => (r['roles'] as string[]).join(', ') },
    { key: 'derniereConnexion', label: 'Dernière connexion', format: 'datetime' },
    { key: 'actif', label: 'Actif', format: 'bool' },
  ],
  actions: [
    {
      label: 'Réinitialiser le mot de passe',
      icon: 'rotate-ccw',
      path: (row) => `${row.id}/mot-de-passe`,
      // Super administrator only, on the other accounts (his own: page "Mon compte").
      visible: (row, user) => isSuperAdmin(user) && !estMoi(row, user),
      fields: [
        {
          key: 'nouveauMotDePasse',
          label: 'Nouveau mot de passe',
          type: 'text',
          required: true,
          maxLength: 100,
          pattern: /^.{8,}$/,
          patternMessage: '8 caractères minimum.',
        },
      ],
      success: 'Mot de passe réinitialisé',
    },
  ],
  fields: [
    { key: 'email', label: 'Email', type: 'email', required: true, maxLength: 150 },
    { key: 'nom', label: 'Nom', type: 'text', required: true, maxLength: 100 },
    { key: 'prenom', label: 'Prénom', type: 'text', required: true, maxLength: 100 },
    {
      key: 'roleIds',
      label: 'Rôles',
      type: 'multiselect',
      optionsUrl: '/admin/roles',
      optionLabel: (r) => `${r['libelle']} (${r['code']})`,
      // SUPER_ADMIN cannot be given (only shown on the super administrator's own account);
      // ADMIN is given or removed by the super administrator only.
      optionFilter: (role, { user, row }) =>
        role['code'] === 'SUPER_ADMIN'
          ? !!row?.['superAdmin']
          : role['code'] !== 'ADMIN' || isSuperAdmin(user),
      hint: 'Ctrl + clic pour en choisir plusieurs.',
    },
    {
      key: 'motDePasse',
      label: 'Mot de passe',
      type: 'text',
      maxLength: 100,
      createOnly: true,
      hint: '8 caractères minimum. Vide = pas encore de mot de passe.',
    },
    {
      key: 'actif',
      label: 'Compte actif',
      type: 'checkbox',
      default: true,
      // The super administrator and one's own account cannot be deactivated.
      visible: ({ user, row }) => !row || (!row['superAdmin'] && row.id !== user?.id),
    },
  ],
};

export const ROLES: CrudConfig = {
  title: 'Rôles et permissions',
  subtitle:
    'Le rôle ADMIN ne peut être ni renommé ni supprimé (modifiable par le super administrateur seul). ' +
    'Le rôle SUPER_ADMIN est géré par le système.',
  endpoint: '/admin/roles',
  entityLabel: 'rôle',
  writePermission: W_ADMIN,
  canEdit: (r, user) =>
    r['code'] !== 'SUPER_ADMIN' && (r['code'] !== 'ADMIN' || isSuperAdmin(user)),
  canDelete: (r) => r['code'] !== 'ADMIN' && r['code'] !== 'SUPER_ADMIN',
  columns: [
    { key: 'code', label: 'Code', strong: true },
    { key: 'libelle', label: 'Libellé' },
    {
      key: 'permissions',
      label: 'Permissions',
      value: (r) => (r['permissions'] as string[]).join(', '),
    },
  ],
  fields: [
    {
      key: 'code',
      label: 'Code',
      type: 'text',
      required: true,
      maxLength: 50,
      pattern: /^[A-Za-z_]{2,50}$/,
      patternMessage: 'Lettres et _ uniquement.',
    },
    { key: 'libelle', label: 'Libellé', type: 'text', required: true, maxLength: 100 },
    {
      key: 'permissionIds',
      label: 'Permissions',
      type: 'multiselect',
      optionsUrl: '/admin/permissions',
      optionLabel: (p) => `${p['module']} — ${p['libelle']}`,
      hint: 'Ctrl + clic pour en choisir plusieurs.',
    },
  ],
};

export const JOURNAL_ACTIONS: CrudConfig = {
  title: 'Historique des actions',
  subtitle: 'Les 500 dernières écritures faites dans l’application (qui, quoi, quand).',
  endpoint: '/admin/journal/actions',
  entityLabel: 'action',
  canCreate: false,
  canEdit: false,
  canDelete: false,
  columns: [
    { key: 'dateHeure', label: 'Date', format: 'datetime', strong: true },
    { key: 'utilisateurEmail', label: 'Utilisateur' },
    { key: 'methode', label: 'Type', format: 'badge', labels: METHODE, badges: METHODE_BADGE },
    { key: 'chemin', label: 'Ressource' },
    { key: 'statutHttp', label: 'Code HTTP', format: 'number' },
    { key: 'adresseIp', label: 'Adresse IP' },
  ],
  filters: [
    { key: 'methode', label: 'Type', options: enumOptions(METHODE) },
    { key: 'utilisateur', label: 'Utilisateur', type: 'text' },
  ],
  fields: [],
};

export const JOURNAL_ACCES: CrudConfig = {
  title: 'Historique des accès aux zones',
  endpoint: '/admin/journal/acces',
  entityLabel: 'passage',
  canCreate: false,
  canEdit: false,
  canDelete: false,
  columns: CONTROLE_ACCES.columns,
  filters: [
    { key: 'resultat', label: 'Résultat', options: enumOptions(RESULTAT) },
    { key: 'zoneId', label: 'Zone', optionsUrl: '/rh/zones' },
  ],
  fields: [],
};
