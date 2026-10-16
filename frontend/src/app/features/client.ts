import { Component, computed, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatDatepickerIntl, MatDatepickerModule } from '@angular/material/datepicker';
import { MatSelectModule } from '@angular/material/select';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { firstValueFrom } from 'rxjs';
import { Api, errorMessage } from '../core/api';
import { formatDateOnly } from '../core/date-only';
import { italianDatepickerLabels } from '../core/italian-datepicker-intl';
import { Booking, Course, Exercise, Lesson, Prescription, Sheet, Subscription } from '../core/models';
import { Confirm } from '../shared/confirm';

@Component({
  imports: [CurrencyPipe, DatePipe, FormsModule, MatButtonModule, MatFormFieldModule,
    MatDatepickerModule, MatInputModule, MatSelectModule, MatProgressBarModule],
  providers: [{ provide: MatDatepickerIntl, useFactory: italianDatepickerLabels }],
  template: `
    <div class="page-heading"><h1>{{ title }}</h1><button mat-button (click)="load()" [disabled]="busy()">Aggiorna</button></div>
    @if (loading()) { <mat-progress-bar mode="indeterminate" aria-label="Caricamento dati personali" /> }
    @if (error()) { <p class="error" role="alert">{{ error() }}</p> }
    @if (success()) { <p class="success" role="status">{{ success() }}</p> }
    @if (mode === 'lezioni') {
      <p>Puoi prenotare se hai un abbonamento attivo valido per la data della lezione. Le prenotazioni già fatte restano valide se l’istruttore rinuncia.</p>
      <div class="filters">
        <mat-form-field><mat-label>Corso</mat-label><mat-select [ngModel]="courseId()" (ngModelChange)="courseId.set($event)">
          <mat-option [value]="null">Tutti</mat-option>
          @for (course of courses(); track course.id) { <mat-option [value]="course.id">{{ course.nome }}</mat-option> }
        </mat-select></mat-form-field>
        <mat-form-field><mat-label>Dal giorno</mat-label>
          <input matInput [matDatepicker]="filterPicker" [ngModel]="filterDate()" (ngModelChange)="setFilterDate($event)" [ngModelOptions]="{standalone:true}" />
          <mat-datepicker-toggle matIconSuffix [for]="filterPicker" aria-label="Apri calendario" />
          <mat-datepicker #filterPicker />
        </mat-form-field>
      </div>
      <div class="cards">
        @for (lesson of filteredLessons(); track lesson.id) {
          <article class="card">
            <span class="badge">{{ lesson.dataLezione | date:'EEEE dd MMMM' }}</span>
            <h2>{{ lesson.nomeCorso ?? courseName(lesson.corsoId) }}</h2>
            <p>{{ lesson.oraInizio.slice(0,5) }}–{{ lesson.oraFine.slice(0,5) }}<br>{{ lesson.postiDisponibili }} posti disponibili</p>
            <p>{{ bookingReason(lesson) }}</p>
            <button mat-flat-button [disabled]="busy() || !!bookingReason(lesson)" (click)="book(lesson)">Prenota</button>
          </article>
        } @empty { @if (!loading()) { <p class="empty">Nessuna lezione per i filtri selezionati.</p> } }
      </div>
    }
    @if (mode === 'prenotazioni') {
      <div class="table-wrap"><table><thead><tr><th scope="col">Lezione</th><th scope="col">Data</th><th scope="col">Stato</th><th scope="col">Azioni</th></tr></thead>
        <tbody>@for (booking of bookings(); track booking.id) {
          <tr><td>{{ bookingCourseName(booking) }}</td><td>{{ bookingDate(booking) | date:'dd/MM/yyyy HH:mm' }}</td>
            <td>{{ booking.stato }}</td><td>
              @if (canCancel(booking)) { <button mat-button (click)="cancel(booking)" [disabled]="busy()">Cancella prenotazione</button> }
            </td></tr>
        } @empty { <tr><td colspan="4">Nessuna prenotazione.</td></tr> }</tbody>
      </table></div>
    }
    @if (mode === 'abbonamenti') {
      <div class="cards">@for (subscription of subscriptions(); track subscription.id) {
        <article class="card"><span class="badge">{{ subscription.stato }}</span><h2>Abbonamento #{{ subscription.id }}</h2>
          <p>{{ subscription.dataInizio | date:'dd/MM/yyyy' }} – {{ subscription.dataFine | date:'dd/MM/yyyy' }}</p>
          <p>Pagato: <strong>{{ subscription.importoTotalePagato | currency:'EUR' }}</strong><br>
            Residuo: <strong>{{ subscription.importoResiduo | currency:'EUR' }}</strong></p>
          <p class="muted">Per rinnovi e pagamenti rivolgiti all’amministratore.</p>
        </article>
      } @empty { @if (!loading()) { <p class="empty">Non hai ancora un abbonamento. Contatta la palestra per attivarlo.</p> } }</div>
    }
    @if (mode === 'scheda') {
      @for (sheet of sheets(); track sheet.id) {
        <section class="card" style="margin-bottom:1rem">
          <span class="badge">{{ sheet.attiva ? 'ATTIVA' : 'STORICO' }}</span><h2>{{ sheet.titolo }}</h2>
          <p>{{ sheet.descrizione }}</p><p class="muted">Creata il {{ sheet.dataCreazione | date:'dd/MM/yyyy' }}</p>
          <div class="table-wrap"><table><thead><tr><th scope="col">Esercizio</th><th scope="col">Serie</th><th scope="col">Ripetizioni</th><th scope="col">Recupero</th><th scope="col">Note</th></tr></thead>
            <tbody>@for (item of sheetExercises(sheet.id); track item.id) {
              <tr><td><strong>{{ exerciseName(item.esercizioId) }}</strong><p>{{ exerciseDescription(item.esercizioId) }}</p></td>
                <td>{{ item.serie }}</td><td>{{ item.ripetizioni }}</td><td>{{ item.recuperoSecondi }} s</td><td>{{ item.note }}</td></tr>
            } @empty { <tr><td colspan="5">Nessun esercizio assegnato.</td></tr> }</tbody>
          </table></div>
        </section>
      } @empty { @if (!loading()) { <p class="empty">Non hai ancora una scheda assegnata. Rivolgiti al tuo istruttore.</p> } }
    }
  `,
})
export class ClientPage {
  private readonly api = inject(Api);
  private readonly route = inject(ActivatedRoute);
  private readonly dialog = inject(MatDialog);
  readonly mode = String(this.route.snapshot.data['mode']);
  readonly title = this.mode === 'lezioni' ? 'Prenota una lezione' : this.mode === 'prenotazioni' ? 'Le mie prenotazioni' :
    this.mode === 'abbonamenti' ? 'I miei abbonamenti' : 'La mia scheda';
  readonly lessons = signal<Lesson[]>([]);
  readonly courses = signal<Course[]>([]);
  readonly bookings = signal<Booking[]>([]);
  readonly subscriptions = signal<Subscription[]>([]);
  readonly sheets = signal<Sheet[]>([]);
  readonly prescriptions = signal<Prescription[]>([]);
  readonly exercises = signal<Exercise[]>([]);
  readonly courseId = signal<number | null>(null);
  readonly fromDate = signal('');
  readonly filterDate = signal<Date | null>(null);
  readonly loading = signal(true);
  readonly busy = signal(false);
  readonly error = signal('');
  readonly success = signal('');
  readonly filteredLessons = computed(() => this.lessons().filter(l =>
    (!this.courseId() || l.corsoId === this.courseId()) && (!this.fromDate() || l.dataLezione >= this.fromDate()))
    .sort((a,b) => (a.dataLezione + a.oraInizio).localeCompare(b.dataLezione + b.oraInizio)));
  setFilterDate(date: Date | null): void {
    this.filterDate.set(date);
    this.fromDate.set(formatDateOnly(date) ?? '');
  }
  constructor() { void this.load(); }
  async load(): Promise<void> {
    this.loading.set(true); this.error.set('');
    try {
      if (this.mode === 'lezioni' || this.mode === 'prenotazioni') {
        const [lessons, courses, bookings, subscriptions] = await Promise.all([
          this.api.get<Lesson[]>('lezioni'), this.api.get<Course[]>('pubblico/corsi'),
          this.api.get<Booking[]>('profilo/prenotazioni'), this.api.get<Subscription[]>('profilo/abbonamenti'),
        ]);
        this.lessons.set(lessons); this.courses.set(courses); this.bookings.set(bookings); this.subscriptions.set(subscriptions);
      } else if (this.mode === 'abbonamenti') this.subscriptions.set(await this.api.get<Subscription[]>('profilo/abbonamenti'));
      else {
        const [sheets, prescriptions, exercises] = await Promise.all([
          this.api.get<Sheet[]>('profilo/schede'), this.api.get<Prescription[]>('profilo/esercizi-scheda'),
          this.api.get<Exercise[]>('profilo/esercizi'),
        ]);
        this.sheets.set(sheets); this.prescriptions.set(prescriptions); this.exercises.set(exercises);
      }
    } catch (error) { this.error.set(errorMessage(error)); }
    finally { this.loading.set(false); }
  }
  courseName(id: number): string { return this.courses().find(c => c.id === id)?.nome ?? `Corso #${id}`; }
  bookingCourseName(booking: Booking): string {
    if (booking.nomeCorso) return booking.nomeCorso;
    const lesson = this.lessons().find(l => l.id === booking.lezioneId);
    return lesson ? this.courseName(lesson.corsoId) : `Lezione #${booking.lezioneId}`;
  }
  bookingDate(booking: Booking): string | null {
    if (booking.dataLezione && booking.oraInizio) return `${booking.dataLezione}T${booking.oraInizio}`;
    const lesson = this.lessons().find(l => l.id === booking.lezioneId);
    return lesson ? `${lesson.dataLezione}T${lesson.oraInizio}` : null;
  }
  bookingReason(lesson: Lesson): string {
    if (lesson.annullata) return 'Lezione annullata';
    if (new Date(`${lesson.dataLezione}T${lesson.oraInizio}`) <= new Date()) return 'Lezione già iniziata';
    if (this.bookings().some(b => b.lezioneId === lesson.id && (b.stato === 'PRENOTATA' || b.stato === 'PRESENTE'))) return 'Hai già una prenotazione';
    if (!lesson.istruttoreId) return 'In attesa di un istruttore';
    if (lesson.postiDisponibili <= 0) return 'Posti esauriti';
    if (!this.subscriptions().some(s => s.stato === 'ATTIVO' && s.dataInizio <= lesson.dataLezione && s.dataFine >= lesson.dataLezione)) {
      return 'Nessun abbonamento valido per questa data';
    }
    return '';
  }
  canCancel(booking: Booking): boolean {
    const date = this.bookingDate(booking);
    return booking.stato === 'PRENOTATA' && date !== null && new Date(date) > new Date();
  }
  async book(lesson: Lesson): Promise<void> {
    if (this.bookingReason(lesson) || this.busy()) return;
    await this.mutate(() => this.api.post('prenotazioni-lezione', { lezioneId: lesson.id }), 'Prenotazione confermata.');
  }
  async cancel(booking: Booking): Promise<void> {
    if (!await firstValueFrom(this.dialog.open<Confirm, string, boolean>(Confirm, {
      data: 'Cancellare questa prenotazione e liberare il posto?',
    }).afterClosed())) return;
    await this.mutate(() => this.api.post(`prenotazioni-lezione/${booking.id}/cancella`, {}), 'Prenotazione cancellata.');
  }
  private async mutate(action: () => Promise<unknown>, message: string): Promise<void> {
    if (this.busy()) return;
    this.busy.set(true); this.error.set(''); this.success.set('');
    try { await action(); this.success.set(message); await this.load(); }
    catch (error) { this.error.set(errorMessage(error)); }
    finally { this.busy.set(false); }
  }
  sheetExercises(id: number): Prescription[] {
    return this.prescriptions().filter(e => e.schedaAllenamentoId === id).sort((a,b) => a.ordine - b.ordine);
  }
  exerciseName(id: number): string { return this.exercises().find(e => e.id === id)?.nome ?? `Esercizio #${id}`; }
  exerciseDescription(id: number): string { return this.exercises().find(e => e.id === id)?.descrizione ?? ''; }
}
