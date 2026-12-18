import { CrudColumn, Row } from './crud.model';

const DATE = new Intl.DateTimeFormat('fr-FR', {
  day: '2-digit',
  month: '2-digit',
  year: 'numeric',
});
const DATE_TIME = new Intl.DateTimeFormat('fr-FR', {
  day: '2-digit',
  month: '2-digit',
  year: 'numeric',
  hour: '2-digit',
  minute: '2-digit',
});
const NUMBER = new Intl.NumberFormat('fr-FR', { maximumFractionDigits: 2 });
/** Tunisian dinar: 3 decimals, as in the passenger module (NUMERIC(10,3)). */
const MONEY = new Intl.NumberFormat('fr-FR', {
  minimumFractionDigits: 3,
  maximumFractionDigits: 3,
});

/** The raw value of a cell. */
export function cellValue(column: CrudColumn, row: Row): unknown {
  return column.value ? column.value(row) : row[column.key];
}

/** The text displayed in a cell. Dates arrive as ISO strings ("2026-11-28T08:30:00"). */
export function formatCell(column: CrudColumn, row: Row): string {
  const value = cellValue(column, row);
  if (value === null || value === undefined || value === '') {
    return '—';
  }
  switch (column.format) {
    case 'date':
      return formatDate(String(value), DATE);
    case 'datetime':
      return formatDate(String(value), DATE_TIME);
    case 'time':
      return String(value).slice(0, 5);
    case 'money':
      return `${MONEY.format(Number(value))} DT`;
    case 'number':
      return NUMBER.format(Number(value));
    case 'bool':
      return value ? 'Oui' : 'Non';
    default:
      return column.labels?.[String(value)] ?? String(value);
  }
}

/** CSS class of a badge cell ('badge-neutral' when the code is unknown). */
export function badgeClass(column: CrudColumn, row: Row): string {
  const value = String(cellValue(column, row));
  return column.badges?.[value] ?? 'badge-neutral';
}

function formatDate(value: string, format: Intl.DateTimeFormat): string {
  // "2026-11-28" alone is read as UTC midnight by Date: add a time to stay on the local day.
  const date = new Date(value.length === 10 ? `${value}T00:00:00` : value);
  return Number.isNaN(date.getTime()) ? value : format.format(date);
}

/** Text of an item in a select loaded from the API. */
export function defaultOptionLabel(item: Row): string {
  for (const key of ['libelle', 'nom', 'designation', 'code', 'numero', 'reference']) {
    const value = item[key];
    if (typeof value === 'string' && value) {
      const code = item['code'];
      return key !== 'code' && typeof code === 'string' && code ? `${code} — ${value}` : value;
    }
  }
  return `#${item.id}`;
}
