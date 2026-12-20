import {
  Component,
  ElementRef,
  OnInit,
  computed,
  inject,
  input,
  signal,
  viewChild,
} from '@angular/core';
import {
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  ValidatorFn,
  Validators,
} from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { forkJoin, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';

import { AuthService } from '../../../core/auth/auth.service';
import { ConfirmService } from '../../../core/services/confirm.service';
import { ToastService } from '../../../core/services/toast.service';
import { Icon } from '../../components/icon/icon';
import { Indicateurs } from '../indicateurs/indicateurs';
import { PageHeader } from '../../components/page-header/page-header';
import { Skeleton } from '../../components/skeleton/skeleton';
import { StateMessage } from '../../components/state-message/state-message';
import { CrudApiService } from '../crud-api.service';
import { badgeClass, defaultOptionLabel, formatCell } from '../crud-format';
import {
  CrudAction,
  CrudColumn,
  CrudConfig,
  CrudContext,
  CrudField,
  CrudFilter,
  Row,
  SelectOption,
} from '../crud.model';

/** What the form above the table is doing. */
type FormMode =
  | { kind: 'create' }
  | { kind: 'edit'; row: Row }
  | { kind: 'action'; row: Row; action: CrudAction };

/**
 * Generic list + form page, driven by a CrudConfig given in the route data:
 *
 *   { path: 'terminaux', component: CrudPage, data: { config: TERMINAUX } }
 *
 * It loads the rows, shows loading / empty / error states, filters, a search box,
 * a create/edit form, row actions and a confirmation before deleting.
 * Buttons that change data are hidden when the user lacks config.writePermission
 * (the backend refuses them anyway).
 */
@Component({
  selector: 'app-crud-page',
  imports: [ReactiveFormsModule, RouterLink, Icon, Indicateurs, PageHeader, Skeleton, StateMessage],
  templateUrl: './crud-page.html',
  styleUrl: './crud-page.css',
})
export class CrudPage implements OnInit {
  private readonly api = inject(CrudApiService);
  private readonly auth = inject(AuthService);
  private readonly toast = inject(ToastService);
  private readonly confirmService = inject(ConfirmService);
  private readonly route = inject(ActivatedRoute);

  /** Given by the route data (withComponentInputBinding). */
  readonly config = input.required<CrudConfig>();

  private readonly formCard = viewChild<ElementRef<HTMLElement>>('formCard');

  protected readonly rows = signal<Row[]>([]);
  protected readonly loading = signal(true);
  protected readonly loadError = signal(false);
  protected readonly saving = signal(false);
  protected readonly search = signal('');
  protected readonly filterValues = signal<Record<string, string>>({});
  /** Choices of the selects, by field or filter key. */
  protected readonly options = signal<Record<string, SelectOption[]>>({});
  /** Keys whose choices were already requested (each list is loaded once). */
  private readonly requestedOptions = new Set<string>();
  protected readonly mode = signal<FormMode | null>(null);
  protected form = new FormGroup<Record<string, FormControl<unknown>>>({});

  protected readonly canWrite = computed(() => {
    const permission = this.config().writePermission;
    return !permission || this.auth.hasPermission(permission);
  });

  /** Rows matching the search box (searches every displayed column). */
  protected readonly visibleRows = computed(() => {
    const term = normalize(this.search());
    if (!term) {
      return this.rows();
    }
    const columns = this.config().columns;
    return this.rows().filter((row) =>
      columns.some((column) => normalize(formatCell(column, row)).includes(term)),
    );
  });

  /** Fields of the open form. */
  protected readonly formFields = computed<CrudField[]>(() => {
    const mode = this.mode();
    if (!mode) {
      return [];
    }
    if (mode.kind === 'action') {
      return mode.action.fields ?? [];
    }
    return this.formFieldsFor(mode.kind === 'create' ? null : mode.row);
  });

  protected readonly formTitle = computed(() => {
    const mode = this.mode();
    const label = this.config().entityLabel;
    if (!mode) {
      return '';
    }
    if (mode.kind === 'action') {
      return `${mode.action.label} : ${this.rowTitle(mode.row)}`;
    }
    return mode.kind === 'create' ? `Nouveau : ${label}` : `Modifier : ${this.rowTitle(mode.row)}`;
  });

  protected readonly formatCell = formatCell;
  protected readonly badgeClass = badgeClass;

  ngOnInit(): void {
    // Filters can be given in the URL: /operations/escales/controles?escaleId=3
    const query = this.route.snapshot.queryParamMap;
    const initial: Record<string, string> = { ...(this.config().initialFilters?.() ?? {}) };
    for (const filter of this.config().filters ?? []) {
      const value = query.get(filter.key);
      if (value) {
        initial[filter.key] = value;
      }
    }
    this.filterValues.set(initial);
    // Only the filter choices are needed now; the form choices load when a form opens.
    this.loadOptions(this.config().filters ?? []);
    this.load();
  }

  protected load(): void {
    this.loading.set(true);
    this.loadError.set(false);
    this.api.list(this.config().endpoint, this.filterValues()).subscribe({
      next: (rows) => {
        this.rows.set(rows);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.loadError.set(true);
      },
    });
  }

  protected setFilter(filter: CrudFilter, value: string): void {
    this.filterValues.update((values) => ({ ...values, [filter.key]: value }));
    this.load();
  }

  protected filterValue(filter: CrudFilter): string {
    return this.filterValues()[filter.key] ?? '';
  }

  protected canEdit(row: Row): boolean {
    const rule = this.config().canEdit ?? true;
    return this.canWrite() && (typeof rule === 'function' ? rule(row, this.auth.user()) : rule);
  }

  protected canDelete(row: Row): boolean {
    const rule = this.config().canDelete ?? true;
    return this.canWrite() && (typeof rule === 'function' ? rule(row, this.auth.user()) : rule);
  }

  protected visibleActions(row: Row): CrudAction[] {
    if (!this.canWrite()) {
      return [];
    }
    const user = this.auth.user();
    return (this.config().actions ?? []).filter(
      (action) => !action.visible || action.visible(row, user),
    );
  }

  protected openCreate(): void {
    this.openForm({ kind: 'create' }, this.formFieldsFor(null), null);
  }

  protected openEdit(row: Row): void {
    this.openForm({ kind: 'edit', row }, this.formFieldsFor(row), row);
  }

  protected async runAction(action: CrudAction, row: Row): Promise<void> {
    if (action.fields?.length) {
      this.openForm({ kind: 'action', row, action }, action.fields, null);
      return;
    }
    if (action.confirm) {
      const confirmed = await this.confirmService.ask({
        title: `${action.label} ?`,
        message: action.confirm,
        confirmLabel: action.label,
        danger: action.danger,
      });
      if (!confirmed) {
        return;
      }
    }
    this.sendAction(action, row, action.body ? action.body(row) : {});
  }

  protected closeForm(): void {
    this.mode.set(null);
  }

  protected async remove(row: Row): Promise<void> {
    const confirmed = await this.confirmService.ask({
      title: `Supprimer ${this.rowTitle(row)} ?`,
      message: `Cette suppression est définitive. Un élément encore utilisé ailleurs ne peut pas être supprimé.`,
      confirmLabel: 'Supprimer',
      danger: true,
    });
    if (!confirmed) {
      return;
    }
    this.api.delete(this.config().endpoint, row.id).subscribe(() => {
      this.toast.success('Suppression effectuée');
      if (this.isEditing(row)) {
        this.mode.set(null);
      }
      this.load();
    });
  }

  protected submit(): void {
    const mode = this.mode();
    if (!mode) {
      return;
    }
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const value = this.readForm(this.formFields());

    if (mode.kind === 'action') {
      const base = mode.action.body ? (mode.action.body(mode.row) as Record<string, unknown>) : {};
      this.sendAction(mode.action, mode.row, { ...base, ...value });
      return;
    }

    const toRequest = this.config().toRequest;
    const body = toRequest ? toRequest(value) : value;
    this.saving.set(true);
    const call =
      mode.kind === 'create'
        ? this.api.create(this.config().endpoint, body)
        : this.api.update(this.config().endpoint, mode.row.id, body);
    call.subscribe({
      next: () => {
        this.saving.set(false);
        this.toast.success(
          mode.kind === 'create' ? 'Ajout enregistré' : 'Modifications enregistrées',
        );
        this.mode.set(null);
        this.load();
      },
      error: () => this.saving.set(false),
    });
  }

  protected showError(key: string): boolean {
    const control = this.form.controls[key];
    return !!control && control.invalid && (control.touched || control.dirty);
  }

  protected errorText(field: CrudField): string {
    const errors = this.form.controls[field.key]?.errors ?? {};
    if (errors['required']) {
      return 'Ce champ est obligatoire.';
    }
    if (errors['pattern']) {
      return field.patternMessage ?? 'Format invalide.';
    }
    if (errors['min']) {
      return `La valeur minimale est ${field.min}.`;
    }
    if (errors['max']) {
      return `La valeur maximale est ${field.max}.`;
    }
    if (errors['maxlength']) {
      return `${field.maxLength} caractères maximum.`;
    }
    if (errors['email']) {
      return 'Email invalide.';
    }
    return 'Valeur invalide.';
  }

  protected fieldOptions(field: CrudField | CrudFilter): SelectOption[] {
    const options = field.options ?? this.options()[field.key] ?? [];
    const optionFilter = 'optionFilter' in field ? field.optionFilter : undefined;
    if (!optionFilter) {
      return options;
    }
    const context = this.formContext();
    return options.filter((option) => !option.item || optionFilter(option.item, context));
  }

  /** The fields of a create (row = null) or edit form, for the logged-in user. */
  private formFieldsFor(row: Row | null): CrudField[] {
    const context: CrudContext = { user: this.auth.user(), row };
    return this.config().fields.filter(
      (field) => (row === null || !field.createOnly) && (!field.visible || field.visible(context)),
    );
  }

  private formContext(): CrudContext {
    const mode = this.mode();
    return { user: this.auth.user(), row: mode && mode.kind !== 'create' ? mode.row : null };
  }

  protected isReadonly(field: CrudField): boolean {
    return this.mode()?.kind === 'edit' && !!field.readonlyOnEdit;
  }

  protected isEditing(row: Row): boolean {
    const mode = this.mode();
    return !!mode && mode.kind !== 'create' && mode.row.id === row.id;
  }

  protected trackColumn(column: CrudColumn): string {
    return column.key;
  }

  /** Short name of a row in titles: its first column. */
  protected rowTitle(row: Row): string {
    const first = this.config().columns[0];
    return first ? formatCell(first, row) : `#${row.id}`;
  }

  private sendAction(action: CrudAction, row: Row, body: unknown): void {
    this.saving.set(true);
    this.api
      .action(this.config().endpoint, action.path(row), action.method ?? 'POST', body)
      .subscribe({
        next: () => {
          this.saving.set(false);
          this.toast.success(action.success);
          this.mode.set(null);
          this.load();
        },
        error: () => this.saving.set(false),
      });
  }

  private openForm(mode: FormMode, fields: CrudField[], row: Row | null): void {
    const controls: Record<string, FormControl<unknown>> = {};
    for (const field of fields) {
      controls[field.key] = new FormControl<unknown>(initialValue(field, row), validatorsOf(field));
    }
    this.form = new FormGroup(controls);
    this.loadOptions(fields);
    for (const field of fields) {
      if (mode.kind === 'edit' && field.readonlyOnEdit) {
        this.form.controls[field.key].disable();
      }
    }
    this.mode.set(mode);
    // Bring the form into view and focus its first input (long tables on small screens).
    setTimeout(() => {
      const card = this.formCard()?.nativeElement;
      card?.scrollIntoView?.({ block: 'nearest' });
      card?.querySelector<HTMLElement>('input:not([disabled]), select, textarea')?.focus();
    });
  }

  /** Form value converted for the API: '' -> null, numbers as numbers. */
  private readForm(fields: CrudField[]): Record<string, unknown> {
    const raw = this.form.getRawValue();
    const value: Record<string, unknown> = {};
    for (const field of fields) {
      const current = raw[field.key];
      if (field.type === 'checkbox') {
        value[field.key] = !!current;
      } else if (field.type === 'multiselect') {
        value[field.key] = Array.isArray(current) ? current : [];
      } else if (current === '' || current === null || current === undefined) {
        value[field.key] = null;
      } else if (field.type === 'number') {
        value[field.key] = Number(current);
      } else if (typeof current === 'string' && field.type !== 'textarea') {
        value[field.key] = current.trim();
      } else {
        value[field.key] = current;
      }
    }
    return value;
  }

  /** Loads, once, the choices of the selects that come from the API. */
  private loadOptions(items: (CrudField | CrudFilter)[]): void {
    const sources = new Map<string, { url: string; label: (item: Row) => string }>();
    for (const item of items) {
      if (item.optionsUrl && !sources.has(item.key) && !this.requestedOptions.has(item.key)) {
        this.requestedOptions.add(item.key);
        sources.set(item.key, {
          url: item.optionsUrl,
          label: item.optionLabel ?? defaultOptionLabel,
        });
      }
    }
    if (sources.size === 0) {
      return;
    }
    const calls = Object.fromEntries(
      [...sources.entries()].map(([key, source]) => [
        key,
        this.api.list(source.url).pipe(
          map((items) => items.map((item) => ({ value: item.id, label: source.label(item), item }))),
          // A list that cannot be loaded (no permission...) leaves an empty select.
          catchError(() => of([] as SelectOption[])),
        ),
      ]),
    );
    forkJoin(calls).subscribe((options) => this.options.update((all) => ({ ...all, ...options })));
  }
}

function normalize(text: string): string {
  return text
    .normalize('NFD')
    .replace(/[̀-ͯ]/g, '') // removes the accents left as separate marks by NFD
    .toLowerCase()
    .trim();
}

function validatorsOf(field: CrudField): ValidatorFn[] {
  const validators: ValidatorFn[] = [];
  if (field.required) {
    validators.push(field.type === 'checkbox' ? Validators.requiredTrue : Validators.required);
  }
  if (field.min !== undefined) {
    validators.push(Validators.min(field.min));
  }
  if (field.max !== undefined) {
    validators.push(Validators.max(field.max));
  }
  if (field.maxLength !== undefined) {
    validators.push(Validators.maxLength(field.maxLength));
  }
  if (field.pattern) {
    validators.push(Validators.pattern(field.pattern));
  }
  if (field.type === 'email') {
    validators.push(Validators.email);
  }
  return validators;
}

/** Value of an input when the form opens: the row value (edit) or the default (create). */
function initialValue(field: CrudField, row: Row | null): unknown {
  const value = row ? row[field.key] : field.default;
  if (field.type === 'multiselect') {
    return Array.isArray(value) ? [...value] : [];
  }
  if (value === null || value === undefined) {
    return field.type === 'checkbox' ? false : '';
  }
  if (field.type === 'datetime' && typeof value === 'string') {
    return value.slice(0, 16); // "2026-11-28T08:30:00" -> "2026-11-28T08:30" (datetime-local)
  }
  if (field.type === 'time' && typeof value === 'string') {
    return value.slice(0, 5);
  }
  return value;
}
