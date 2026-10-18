import { Component, computed, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatDatepickerIntl, MatDatepickerModule } from '@angular/material/datepicker';
import { MatSelectModule } from '@angular/material/select';
import { MatPaginatorIntl, MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { firstValueFrom } from 'rxjs';
import { Auth } from '../core/auth';
import { Api, errorMessage } from '../core/api';
import { formatDateOnly, parseDateOnly } from '../core/date-only';
import { italianDatepickerLabels } from '../core/italian-datepicker-intl';
import { Confirm, ConfirmData } from '../shared/confirm';
import { Field, FieldValue, ResourceConfig, resources, Row } from './resource.config';

function italianPaginator(): MatPaginatorIntl {
  const labels = new MatPaginatorIntl();
  labels.itemsPerPageLabel = 'Elementi per pagina:';
  labels.nextPageLabel = 'Pagina successiva';
  labels.previousPageLabel = 'Pagina precedente';
  labels.firstPageLabel = 'Prima pagina';
  labels.lastPageLabel = 'Ultima pagina';
  labels.getRangeLabel = (page, size, length) => length === 0 ? '0 di 0' :
    `${page * size + 1}–${Math.min((page + 1) * size, length)} di ${length}`;
  return labels;
}

@Component({
  imports: [ReactiveFormsModule, RouterLink, CurrencyPipe, DatePipe, MatButtonModule, MatCheckboxModule,
    MatDatepickerModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatPaginatorModule, MatProgressBarModule],
  providers: [
    { provide: MatPaginatorIntl, useFactory: italianPaginator },
    { provide: MatDatepickerIntl, useFactory: italianDatepickerLabels },
  ],
  styles: [`
    .audit-details { display: flex; flex-wrap: wrap; gap: .5rem 1.5rem; margin: .25rem 0; }
    .audit-details div { display: flex; gap: .35rem; }
    .audit-details dt { font-weight: 600; }
    .audit-details dd { margin: 0; }
  `],
  template: `
    <div class="page-heading"><h1>{{ config.title }}</h1><div class="actions">
      @if (config.prescriptions) { <a mat-button routerLink="/istruttore/schede">Torna alle schede</a> }
      <button mat-button (click)="load()" [disabled]="busy()">Aggiorna</button>
      @if (!config.available && !config.deleteOnly) { <button mat-flat-button (click)="edit()" [disabled]="busy()">Nuovo</button> }
    </div></div>
    @if (config.available) { <p>Prendi in carico una lezione senza cambiare orari o prenotazioni.</p> }
    @if (config.endpoint === 'lezioni') { <p class="muted">La rinuncia rende la lezione disponibile ad altri istruttori. L’annullamento blocca invece la lezione.</p> }
    @if (loading()) { <mat-progress-bar mode="indeterminate" aria-label="Caricamento" /> }
    @if (error()) { <div class="error" role="alert">{{ error() }}</div> }
    @if (success()) { <div class="success" role="status">{{ success() }}</div> }
    @if (resetUser(); as row) {
      <section class="card">
        <h2>Reimposta password per {{ text(row['nome']) }} {{ text(row['cognome']) }}</h2>
        <p>La nuova password va consegnata personalmente. Tutti gli accessi precedenti saranno revocati.</p>
        <mat-form-field><mat-label>Nuova password (8–72 byte)</mat-label>
          <input matInput type="password" [formControl]="resetPassword" autocomplete="new-password" /></mat-form-field>
        <div class="actions">
          <button mat-flat-button (click)="saveReset()" [disabled]="busy()">Reimposta</button>
          <button mat-button (click)="resetUser.set(null)">Annulla</button>
        </div>
      </section>
    }
    @if (editing()) {
      <section class="card">
        <h2>{{ selectedId() ? 'Modifica #' + selectedId() : 'Nuovo elemento' }}</h2>
        <form [formGroup]="form" (ngSubmit)="save()">
          <div class="form-grid">
            @for (field of visibleFields(); track field.key) {
              @if (field.type === 'boolean') {
                <mat-checkbox [formControlName]="field.key">{{ field.label }}</mat-checkbox>
              } @else {
                <mat-form-field>
                  <mat-label>{{ field.label }}</mat-label>
                  @if (field.type === 'select' || field.type === 'multi') {
                    <mat-select [formControlName]="field.key" [multiple]="field.type === 'multi'">
                      @if (!field.required) { <mat-option [value]="null">Nessuno (bozza)</mat-option> }
                      @for (option of options(field); track option.value) {
                        <mat-option [value]="option.value">{{ option.label }}</mat-option>
                      }
                    </mat-select>
                  } @else if (field.type === 'textarea') {
                    <textarea matInput [formControlName]="field.key" rows="3"></textarea>
                  } @else if (field.type === 'date') {
                    <input matInput [matDatepicker]="picker" [formControlName]="field.key" />
                  } @else {
                    <input matInput [formControlName]="field.key" [type]="field.type" [min]="field.min ?? ''"
                      [max]="field.max ?? ''" [step]="field.step ?? (field.type === 'datetime-local' ? '1' : 'any')"
                      [autocomplete]="field.type === 'password' ? 'new-password' : 'off'" />
                  }
                  @if (field.type === 'date') {
                    <mat-datepicker-toggle matIconSuffix [for]="picker" aria-label="Apri calendario" />
                  }
                  <mat-datepicker #picker />
                  <mat-error>Valore obbligatorio o non valido: {{ field.label }}</mat-error>
                </mat-form-field>
              }
            }
          </div>
          <div class="form-actions">
            <button mat-flat-button type="submit" [disabled]="busy()">Salva</button>
            <button mat-button type="button" (click)="editing.set(false)" [disabled]="busy()">Annulla</button>
          </div>
        </form>
      </section>
    }
    <div class="filters">
      <mat-form-field><mat-label>Cerca nell’elenco</mat-label>
        <input matInput [value]="search()" (input)="setSearch($event)" /></mat-form-field>
    </div>
    <div class="table-wrap">
      <table>
        <thead><tr>@for (column of config.columns; track column.key) { <th scope="col">{{ column.label }}</th> }<th scope="col">Azioni</th></tr></thead>
        <tbody>
          @for (row of pageRows(); track row.id) {
            <tr>
              @for (column of config.columns; track column.key) {
                <td>
                  @switch (column.format) {
                    @case ('date') { {{ text(row[column.key]) | date:'dd/MM/yyyy' }} }
                    @case ('currency') { {{ numeric(row[column.key]) | currency:'EUR' }} }
                    @case ('boolean') { {{ row[column.key] ? 'Sì' : 'No' }} }
                    @case ('time') { {{ text(row[column.key]).slice(0,5) }} }
                    @case ('reference') { {{ column.key === 'corsoId' && row['nomeCorso'] ? text(row['nomeCorso']) : referenceLabel(column.key, row[column.key]) }} }
                    @default { {{ text(row[column.key]) }} }
                  }
                </td>
              }
              <td><div class="actions">
                @if (showAuditDetails()) {
                  <button mat-button type="button" [attr.aria-expanded]="isAuditExpanded(row.id)"
                    [attr.aria-controls]="'audit-details-' + row.id" (click)="toggleAudit(row.id)">
                    {{ isAuditExpanded(row.id) ? 'Nascondi audit' : 'Mostra audit' }}
                  </button>
                }
                @if (config.available) {
                  <button mat-button (click)="lessonAction(row,'presa-in-carico')" [disabled]="busy()">Prendi in carico</button>
                } @else {
                  @if (!config.deleteOnly) { <button mat-button (click)="edit(row)" [disabled]="busy()">Modifica</button> }
                  @if (config.endpoint === 'lezioni' && canRelease(row)) {
                    <button mat-button (click)="lessonAction(row,'rinuncia')" [disabled]="busy()">Rinuncia</button>
                  }
                  @if (config.sheet) { <a mat-button [routerLink]="['/istruttore/schede',row.id,'esercizi']">Esercizi</a> }
                  @if (config.role) { <button mat-button (click)="openReset(row)" [disabled]="busy()">Reset password</button> }
                  <button mat-button (click)="remove(row)" [disabled]="busy()">{{ config.deleteLabel ?? 'Elimina' }}</button>
                }
              </div></td>
            </tr>
            @if (showAuditDetails()) {
              <tr [id]="'audit-details-' + row.id" [hidden]="!isAuditExpanded(row.id)">
                <td [attr.colspan]="config.columns.length + 1">
                  <dl class="audit-details">
                    <div><dt>Creato il</dt><dd>{{ auditTimestamp(row['createdAt']) }}</dd></div>
                    <div><dt>Creato da</dt><dd>{{ auditActor(row['createdBy']) }}</dd></div>
                    <div><dt>Ultima modifica</dt><dd>{{ auditTimestamp(row['updatedAt']) }}</dd></div>
                    <div><dt>Modificato da</dt><dd>{{ auditActor(row['updatedBy']) }}</dd></div>
                  </dl>
                </td>
              </tr>
            }
          } @empty {
            <tr><td [attr.colspan]="config.columns.length + 1">{{ loading() ? 'Caricamento…' : error() ? 'Elenco non disponibile.' : 'Nessun elemento trovato.' }}</td></tr>
          }
        </tbody>
      </table>
      <mat-paginator [length]="filteredRows().length" [pageSize]="pageSize()" [pageIndex]="pageIndex()"
        [pageSizeOptions]="[10,25,50]" (page)="paginate($event)" aria-label="Paginazione elenco" />
    </div>
  `,
})
export class ResourcePage {
  private readonly api = inject(Api);
  private readonly auth = inject(Auth);
  private readonly route = inject(ActivatedRoute);
  private readonly dialog = inject(MatDialog);
  readonly config: ResourceConfig = resources[String(this.route.snapshot.data['resource'])];
  readonly sheetId = Number(this.route.snapshot.paramMap.get('id'));
  readonly rows = signal<Row[]>([]);
  readonly references = signal<Record<string, Row[]>>({});
  readonly loading = signal(true);
  readonly busy = signal(false);
  readonly error = signal('');
  readonly success = signal('');
  readonly editing = signal(false);
  readonly selectedId = signal<number | null>(null);
  readonly resetUser = signal<Row | null>(null);
  readonly resetPassword = new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.minLength(8)] });
  readonly search = signal('');
  readonly pageIndex = signal(0);
  readonly pageSize = signal(10);
  readonly expandedAuditIds = signal<Set<number>>(new Set());
  readonly showAuditDetails = computed(() =>
    this.config.auditDetails === true && this.auth.user()?.ruolo === 'AMMINISTRATORE');
  form = new FormGroup<Record<string, FormControl<FieldValue>>>({});
  readonly visibleFields = computed(() => this.config.fields.filter(f => !f.createOnly || !this.selectedId()));
  readonly filteredRows = computed(() => this.rows().filter(row => {
    if (this.config.role && row['ruolo'] !== this.config.role) return false;
    if (this.config.prescriptions && row['schedaAllenamentoId'] !== this.sheetId) return false;
    return this.config.columns.some(col => {
      const value = col.format === 'reference' ? this.referenceLabel(col.key, row[col.key]) : this.text(row[col.key]);
      return value.toLocaleLowerCase('it').includes(this.search().toLocaleLowerCase('it'));
    });
  }));
  readonly pageRows = computed(() => this.filteredRows().slice(this.pageIndex() * this.pageSize(), (this.pageIndex() + 1) * this.pageSize()));

  constructor() { void this.load(); }

  async load(): Promise<void> {
    this.loading.set(true); this.error.set('');
    try {
      const sources = [...new Set([
        ...this.config.fields.flatMap(f => f.source ? [f.source] : []),
        ...(this.config.referenceSources ?? []),
      ])];
      const [rows, ...references] = await Promise.all([
        this.api.get<Row[]>(this.config.endpoint), ...sources.map(source => this.api.get<Row[]>(source)),
      ]);
      this.rows.set(rows);
      this.references.set(Object.fromEntries(sources.map((source, index) => [source, references[index]])));
      this.pageIndex.set(0);
    } catch (error) { this.error.set(errorMessage(error)); }
    finally { this.loading.set(false); }
  }

  options(field: Field): { value: string | number; label: string }[] {
    if (field.values) return field.values.map(value => ({ value, label: value.replaceAll('_', ' ') }));
    return (this.references()[field.source ?? ''] ?? []).filter(r => !field.role || r['ruolo'] === field.role)
      .map(row => ({ value: row.id, label: this.rowLabel(row) }));
  }

  private rowLabel(row: Row): string {
    if (typeof row['nome'] === 'string') return `${row['nome']} ${this.text(row['cognome'])}`.trim();
    if (typeof row['titolo'] === 'string') return row['titolo'];
    if (row['utenteId'] != null && row['tariffaAbbonamentoId'] != null) return this.subscriptionLabel(row);
    if (row['utenteId'] != null) return `#${row.id} · cliente #${this.text(row['utenteId'])} · ${this.text(row['dataFine'])}`;
    return `#${row.id}`;
  }

  private subscriptionLabel(row: Row): string {
    const user = this.references()['utenti']?.find(r => r.id === row['utenteId']);
    const tariff = this.references()['tariffe-abbonamento']?.find(r => r.id === row['tariffaAbbonamentoId']);
    const customerLabel = user
      ? `${this.text(user['nome'])} ${this.text(user['cognome'])}`.trim()
      : `Cliente #${this.text(row['utenteId'])}`;
    const tariffLabel = typeof tariff?.['nome'] === 'string'
      ? tariff['nome']
      : `Tariffa #${this.text(row['tariffaAbbonamentoId'])}`;
    const start = parseDateOnly(row['dataInizio']);
    const end = parseDateOnly(row['dataFine']);
    const dateLabel = start && end
      ? `${new Intl.DateTimeFormat('it-IT', { day: 'numeric', month: 'short' }).format(start)} – ${new Intl.DateTimeFormat('it-IT', { day: 'numeric', month: 'short', year: 'numeric' }).format(end)}`
      : [row['dataInizio'], row['dataFine']].filter(value => typeof value === 'string').join(' – ');
    const state = this.text(row['stato']).replaceAll('_', ' ').toLocaleLowerCase('it');
    const stateLabel = state ? `${state[0].toLocaleUpperCase('it')}${state.slice(1)}` : '';
    return [customerLabel, tariffLabel, dateLabel, stateLabel].filter(Boolean).join(' · ');
  }

  referenceLabel(key: string, value: unknown): string {
    if (value == null) return 'Bozza';
    const field = this.config.fields.find(f => f.key === key);
    const row = (this.references()[field?.source ?? ''] ?? []).find(r => r.id === value);
    return row ? this.rowLabel(row) : `#${this.text(value)}`;
  }

  isAuditExpanded(id: number): boolean {
    return this.expandedAuditIds().has(id);
  }

  toggleAudit(id: number): void {
    this.expandedAuditIds.update(expanded => {
      const next = new Set(expanded);
      if (next.has(id)) next.delete(id);
      else next.add(id);
      return next;
    });
  }

  auditTimestamp(value: unknown): string {
    if (typeof value !== 'string' || !value) return '—';
    const parsed = new Date(value);
    return Number.isNaN(parsed.getTime())
      ? value
      : new Intl.DateTimeFormat('it-IT', { dateStyle: 'medium', timeStyle: 'short' }).format(parsed);
  }

  auditActor(value: unknown): string {
    return value == null ? '—' : `#${this.text(value)}`;
  }

  edit(row?: Row): void {
    this.error.set(''); this.success.set(''); this.resetUser.set(null);
    this.selectedId.set(row?.id ?? null);
    const controls: Record<string, FormControl<FieldValue>> = {};
    for (const field of this.visibleFields()) {
      const raw = row?.[field.key];
      let value: FieldValue = field.type === 'date' ? parseDateOnly(raw) ?? this.localDate() :
        !row && this.config.endpoint === 'pagamenti' && field.key === 'oraPagamento' ? this.localTime() :
        typeof raw === 'string' || typeof raw === 'number' || typeof raw === 'boolean' ? raw :
        Array.isArray(raw) && raw.every((v): v is string => typeof v === 'string') ? raw :
        field.type === 'boolean' ? field.key === 'annullata' ? false : field.key === 'attiva' && this.config.sheet ? false : true :
        field.type === 'multi' ? [] :
        field.type === 'select' ? field.values?.[0] ?? null : field.type === 'number' ? field.min ?? 1 : '';
      if (field.type === 'time' && typeof value === 'string') value = value.slice(0, 5);
      if (field.type === 'datetime-local' && typeof value === 'string') value = value.slice(0, 19);
      const validators = [];
      if (field.required) validators.push(Validators.required);
      if (field.type === 'email') validators.push(Validators.email);
      if (field.type === 'password') validators.push(Validators.minLength(8));
      if (field.min !== undefined) validators.push(Validators.min(field.min));
      if (field.max !== undefined) validators.push(field.type === 'number' ? Validators.max(field.max) : Validators.maxLength(field.max));
      controls[field.key] = new FormControl<FieldValue>({
        value, disabled: this.config.endpoint === 'lezioni' && field.key === 'corsoId' && row !== undefined,
      }, validators);
      if (field.source && row && typeof raw === 'number' &&
          !(this.references()[field.source] ?? []).some(r => r.id === raw)) {
        this.references.update(current => ({
          ...current,
          [field.source ?? '']: [...(current[field.source ?? ''] ?? []), {
            id: raw, nome: field.key === 'corsoId' && typeof row['nomeCorso'] === 'string' ? row['nomeCorso'] : `#${raw}`,
          }],
        }));
      }
    }
    this.form = new FormGroup(controls);
    this.editing.set(true);
  }

  async save(): Promise<void> {
    this.form.markAllAsTouched();
    if (this.form.invalid || this.busy()) return;
    const body: Record<string, FieldValue> = this.form.getRawValue();
    for (const field of this.visibleFields()) {
      if (field.type === 'date') {
        const value = body[field.key];
        body[field.key] = value instanceof Date ? formatDateOnly(value) : value;
      }
    }
    if (this.config.role) body['ruolo'] = this.config.role;
    if (this.config.prescriptions) body['schedaAllenamentoId'] = this.sheetId;
    if (this.config.endpoint === 'pagamenti') {
      const subscription = this.references()['abbonamenti']?.find(r => r.id === body['abbonamentoId']);
      if (typeof subscription?.['tariffaAbbonamentoId'] !== 'number') {
        this.error.set('Seleziona un abbonamento valido.'); return;
      }
      body['tariffaAbbonamentoId'] = subscription['tariffaAbbonamentoId'];
    }
    this.busy.set(true); this.error.set(''); this.success.set('');
    try {
      const id = this.selectedId();
      if (id) await this.api.put<Row>(`${this.config.endpoint}/${id}`, body);
      else await this.api.post<Row>(this.config.endpoint, body);
      this.editing.set(false);
      this.success.set('Dati salvati.');
      await this.load();
    } catch (error) { this.error.set(errorMessage(error)); }
    finally { this.busy.set(false); }
  }

  async remove(row: Row): Promise<void> {
    if (this.busy()) return;
    this.busy.set(true); this.error.set(''); this.success.set('');
    try {
      const confirmation = this.config.deletionPreview
        ? await this.api.get<ConfirmData>(`${this.config.endpoint}/${row.id}/eliminazione-preview`)
        : 'Eliminare questo elemento?';
      if (!await this.confirm(confirmation)) return;
      await this.api.delete(`${this.config.endpoint}/${row.id}`);
      this.success.set('Eliminazione completata.');
      await this.load();
    } catch (error) { this.error.set(errorMessage(error)); }
    finally { this.busy.set(false); }
  }

  canRelease(row: Row): boolean {
    return row['annullata'] === false && typeof row['dataLezione'] === 'string' &&
      typeof row['oraInizio'] === 'string' && new Date(`${row['dataLezione']}T${row['oraInizio']}`) > new Date();
  }

  async lessonAction(row: Row, action: 'rinuncia' | 'presa-in-carico'): Promise<void> {
    if (!await this.confirm(action === 'rinuncia' ? 'Rendere questa lezione disponibile senza cancellare le prenotazioni?' : 'Prendere in carico questa lezione?')) return;
    await this.mutate(() => this.api.post(`lezioni/${row.id}/${action}`, {}), 'Assegnazione aggiornata.');
  }

  openReset(row: Row): void {
    this.editing.set(false); this.resetPassword.reset(); this.resetUser.set(row); this.error.set(''); this.success.set('');
  }
  async saveReset(): Promise<void> {
    this.resetPassword.markAsTouched();
    const row = this.resetUser();
    if (!row || this.resetPassword.invalid || this.busy()) return;
    if (!await this.confirm('Reimpostare la password e revocare gli accessi precedenti?')) return;
    await this.mutate(() => this.api.post(`utenti/${row.id}/reset-password`, {
      nuovaPassword: this.resetPassword.value,
    }), 'Password reimpostata. Consegna la nuova password al destinatario.');
    if (!this.error()) { this.resetPassword.reset(); this.resetUser.set(null); }
  }

  private async mutate(action: () => Promise<unknown>, message: string): Promise<void> {
    if (this.busy()) return;
    this.busy.set(true); this.error.set(''); this.success.set('');
    try { await action(); this.success.set(message); await this.load(); }
    catch (error) { this.error.set(errorMessage(error)); }
    finally { this.busy.set(false); }
  }
  private async confirm(message: string | ConfirmData): Promise<boolean> {
    return await firstValueFrom(this.dialog.open<Confirm, string | ConfirmData, boolean>(Confirm, { data: message }).afterClosed()) === true;
  }
  paginate(event: PageEvent): void { this.pageIndex.set(event.pageIndex); this.pageSize.set(event.pageSize); }
  setSearch(event: Event): void {
    if (event.target instanceof HTMLInputElement) { this.search.set(event.target.value); this.pageIndex.set(0); }
  }
  text(value: unknown): string {
    return Array.isArray(value) ? value.map(v => String(v)).join(', ') : value == null ? '' : String(value);
  }
  numeric(value: unknown): number | null { return typeof value === 'number' ? value : null; }
  private localDate(): Date {
    const now = new Date();
    return new Date(now.getFullYear(), now.getMonth(), now.getDate());
  }
  private localTime(): string {
    const now = new Date();
    return `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`;
  }
}
