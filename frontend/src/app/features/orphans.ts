import { Component, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { Api, errorMessage } from '../core/api';
import { Auth } from '../core/auth';
import { Row } from './resource.config';

interface Orphans {
  corsi: Row[];
  lezioni: Row[];
  schede: Row[];
}

interface Instructor { id: number; nome: string; cognome: string; }

@Component({
  imports: [MatButtonModule, MatProgressBarModule],
  template: `
    <div class="page-heading"><h1>Elementi da assegnare</h1>
      <button mat-button (click)="load()" [disabled]="busy()">Aggiorna</button>
    </div>
    <p>Corsi, lezioni e schede senza istruttore. Le prenotazioni esistenti vengono mantenute.</p>
    @if (isAdmin()) {
      <label for="instructor">Istruttore assegnatario</label>
      <select id="instructor" [value]="selectedInstructor()" (change)="selectInstructor($event)">
        <option value="">Seleziona un istruttore</option>
        @for (instructor of instructors(); track instructor.id) {
          <option [value]="instructor.id">{{ instructor.nome }} {{ instructor.cognome }}</option>
        }
      </select>
    }
    @if (loading()) { <mat-progress-bar mode="indeterminate" aria-label="Caricamento" /> }
    @if (error()) { <div class="error" role="alert">{{ error() }}</div> }
    @if (success()) { <div class="success" role="status">{{ success() }}</div> }
    <section class="card">
      <h2>Corsi ({{ orphans().corsi.length }})</h2>
      @for (course of orphans().corsi; track course.id) {
        <div class="actions"><span>{{ text(course['nome']) }} · #{{ course.id }}</span>
          <button mat-button (click)="take('corsi', course.id)" [disabled]="busy()">Assegna</button></div>
      } @empty { <p>Nessun corso da assegnare.</p> }
    </section>
    <section class="card">
      <h2>Lezioni future ({{ orphans().lezioni.length }})</h2>
      @for (lesson of orphans().lezioni; track lesson.id) {
        <div class="actions"><span>{{ text(lesson['nomeCorso']) }} · {{ text(lesson['dataLezione']) }} {{ text(lesson['oraInizio']).slice(0,5) }} · posti disponibili {{ text(lesson['postiDisponibili']) }}</span>
          <button mat-button (click)="take('lezioni', lesson.id)" [disabled]="busy()">Assegna</button></div>
      } @empty { <p>Nessuna lezione futura da assegnare.</p> }
    </section>
    <section class="card">
      <h2>Schede ({{ orphans().schede.length }})</h2>
      @for (sheet of orphans().schede; track sheet.id) {
        <div class="actions"><span>{{ text(sheet['titolo']) }} · #{{ sheet.id }}@if (sheet['utenteId'] != null) { · cliente #{{ text(sheet['utenteId']) }} }</span>
          <button mat-button (click)="take('schede', sheet.id)" [disabled]="busy()">Assegna</button></div>
      } @empty { <p>Nessuna scheda da assegnare.</p> }
    </section>
  `,
})
export class OrphansPage {
  private readonly api = inject(Api);
  private readonly auth = inject(Auth);
  readonly orphans = signal<Orphans>({ corsi: [], lezioni: [], schede: [] });
  readonly instructors = signal<Instructor[]>([]);
  readonly selectedInstructor = signal('');
  readonly loading = signal(true);
  readonly busy = signal(false);
  readonly error = signal('');
  readonly success = signal('');
  readonly isAdmin = () => this.auth.user()?.ruolo === 'AMMINISTRATORE';

  constructor() { void this.load(); }

  async load(): Promise<void> {
    this.loading.set(true); this.error.set('');
    try {
      const [orphans, instructors] = await Promise.all([
        this.api.get<Orphans>('da-assegnare'),
        this.isAdmin() ? this.api.get<Instructor[]>('utenti/selettore-istruttori') : Promise.resolve([]),
      ]);
      this.orphans.set(orphans);
      this.instructors.set(instructors);
      if (!this.selectedInstructor() && instructors.length) {
        this.selectedInstructor.set(String(instructors[0].id));
      }
    } catch (error) { this.error.set(errorMessage(error)); }
    finally { this.loading.set(false); }
  }

  selectInstructor(event: Event): void {
    if (event.target instanceof HTMLSelectElement) this.selectedInstructor.set(event.target.value);
  }

  async take(type: 'corsi' | 'lezioni' | 'schede', id: number): Promise<void> {
    if (this.busy()) return;
    if (this.isAdmin() && !this.selectedInstructor()) {
      this.error.set('Seleziona l’istruttore a cui assegnare l’elemento.');
      return;
    }
    this.busy.set(true); this.error.set(''); this.success.set('');
    try {
      await this.api.post(`da-assegnare/${type}/${id}/presa-in-carico`,
        this.isAdmin() ? { istruttoreId: Number(this.selectedInstructor()) } : {});
      this.success.set('Elemento assegnato.');
      await this.load();
    } catch (error) { this.error.set(errorMessage(error)); }
    finally { this.busy.set(false); }
  }

  text(value: unknown): string { return value == null ? '' : String(value); }
}
