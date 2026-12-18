import { Permission, UtilisateurConnecte } from '../../core/auth/auth.model';
import { IconName } from '../components/icon/icons';

/**
 * Configuration of a CrudPage: a list + form page described as data.
 *
 * Most tables of the airport (terminals, suppliers, warehouses...) need the same screen:
 * a table, a filter bar, a create/edit form, a delete button with confirmation.
 * Instead of writing 100 similar components, each module describes its resources
 * with a CrudConfig, and the CrudPage component builds the screen.
 */

/** A row received from the API. */
export type Row = Record<string, unknown> & { id: number };

export type FieldType =
  'text' | 'textarea' | 'email' | 'number' | 'date' | 'datetime' | 'time' | 'select' | 'multiselect'
  | 'checkbox';

export interface SelectOption {
  value: string | number | boolean;
  label: string;
  /** The API row behind a loaded choice (used by CrudField.optionFilter). */
  item?: Row;
}

/** Who is using the page and what the form is doing: for rules that depend on the user. */
export interface CrudContext {
  user: UtilisateurConnecte | null;
  /** The edited row, or null in a create form. */
  row: Row | null;
}

/** A rule on one row that may depend on the logged-in user (the backend checks it again). */
export type RowRule = (row: Row, user: UtilisateurConnecte | null) => boolean;

/** One input of the form. */
export interface CrudField {
  /** Name of the property in the JSON request (and in the response, to fill the form). */
  key: string;
  label: string;
  type: FieldType;
  required?: boolean;
  min?: number;
  max?: number;
  maxLength?: number;
  /** Regular expression the value must match, with its error message. */
  pattern?: RegExp;
  patternMessage?: string;
  /** Fixed choices of a select (often from a "labels" constant, see enumOptions). */
  options?: SelectOption[];
  /** Choices loaded from the API, for example '/operations/compagnies'. */
  optionsUrl?: string;
  /** Text of a loaded choice (default: libelle, nom, code...). */
  optionLabel?: (item: Row) => string;
  /** Value of a new form (default: empty). */
  default?: unknown;
  /** Small help text under the input. */
  hint?: string;
  /** The field is shown but cannot be changed when editing (for example a reference). */
  readonlyOnEdit?: boolean;
  /** The field only exists when creating. */
  createOnly?: boolean;
  /** Step of a number input (0.01 for an amount). */
  step?: number;
  /** The field is shown only when this returns true (for example only for some users). */
  visible?: (context: CrudContext) => boolean;
  /** Keeps only some of the loaded choices (optionsUrl). */
  optionFilter?: (item: Row, context: CrudContext) => boolean;
}

export type ColumnFormat =
  'text' | 'date' | 'datetime' | 'time' | 'money' | 'number' | 'bool' | 'badge';

/** One column of the table. */
export interface CrudColumn {
  key: string;
  label: string;
  format?: ColumnFormat;
  /** Readable text of each code (badge or text): { PROGRAMME: 'Programmé' }. */
  labels?: Record<string, string>;
  /** CSS badge class of each code: { ANNULE: 'badge-danger' }. */
  badges?: Record<string, string>;
  /** Computed value instead of row[key]. */
  value?: (row: Row) => unknown;
  /** Displayed in bold (usually the first column). */
  strong?: boolean;
}

/** A business action on one row: "Valider", "Annuler", "Réceptionner"... */
export interface CrudAction {
  label: string;
  icon?: IconName;
  /** URL relative to the endpoint of the page: (row) => `${row.id}/validation`. */
  path: (row: Row) => string;
  method?: 'POST' | 'PUT';
  /** Shown only when this returns true (for example only for a draft invoice). */
  visible?: RowRule;
  /** Question asked before acting (without fields). */
  confirm?: string;
  danger?: boolean;
  /** Values to type before sending (a reason, a new status...). The form opens above the table. */
  fields?: CrudField[];
  /** Fixed body sent with the request. */
  body?: (row: Row) => unknown;
  /** Toast shown on success. */
  success: string;
}

/** A link from a row to another page (detail, child list...). */
export interface CrudLink {
  label: string;
  icon?: IconName;
  route: (row: Row) => string;
  queryParams?: (row: Row) => Record<string, string | number>;
}

/** A filter of the toolbar, sent as a query parameter (?statut=OUVERT). */
export interface CrudFilter {
  key: string;
  label: string;
  type?: 'select' | 'text' | 'date';
  options?: SelectOption[];
  optionsUrl?: string;
  optionLabel?: (item: Row) => string;
}

export interface CrudConfig {
  title: string;
  subtitle?: string;
  /** API path after /api, for example '/operations/terminaux'. */
  endpoint: string;
  /** Name of one element, used in messages: "terminal". */
  entityLabel: string;
  columns: CrudColumn[];
  fields: CrudField[];
  filters?: CrudFilter[];
  actions?: CrudAction[];
  links?: CrudLink[];
  /** Permission needed to create, edit, delete and act. Without it, these buttons are hidden. */
  writePermission?: Permission;
  canCreate?: boolean;
  canEdit?: boolean | RowRule;
  canDelete?: boolean | RowRule;
  /** Changes the form value before sending (computed fields...). */
  toRequest?: (value: Record<string, unknown>) => Record<string, unknown>;
  /** Text of the search box; no search box when absent. */
  searchPlaceholder?: string;
  /** Dashboard cards shown above the list (endpoint answering Indicateur[]). */
  dashboardEndpoint?: string;
  /** Filters applied when the page opens, computed at that moment (e.g. today's date). */
  initialFilters?: () => Record<string, string>;
  emptyMessage?: string;
}

/** Converts a { CODE: 'Label' } constant into select options. */
export function enumOptions(labels: Record<string, string>): SelectOption[] {
  return Object.entries(labels).map(([value, label]) => ({ value, label }));
}
