import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { Api, errorMessage } from '../core/api';
import { Course } from '../core/models';

@Component({
  imports: [RouterLink, DatePipe, MatButtonModule, MatProgressBarModule],
  template: `
    <section class="hero">
      <span>LA TUA PALESTRA, SEMPRE CON TE</span>
      <h1>Trova il tuo ritmo.<br>Allenati con Calisteo.</h1>
      <p>Scopri i corsi, segui il tuo percorso e prenota le lezioni dalla tua area personale.</p>
      <a mat-flat-button routerLink="/registrazione">Crea il tuo account</a>
      <a mat-button routerLink="/login" style="color:white">Hai un account? Accedi</a>
    </section>
    <div class="page-heading"><h2>I nostri corsi</h2><button mat-button (click)="load()">Aggiorna</button></div>
    @if (loading()) { <mat-progress-bar mode="indeterminate" aria-label="Caricamento corsi" /> }
    @if (error()) { <p class="error" role="alert">{{ error() }}</p> }
    <div class="cards">
      @for (course of courses(); track course.id) {
        <article class="card">
          <span class="badge">{{ course.giorniSettimana.join(' · ') }}</span>
          <h2>{{ course.nome }}</h2><p>{{ course.descrizione }}</p>
          <p>{{ course.oraInizio.slice(0,5) }}–{{ course.oraFine.slice(0,5) }}<br>
            {{ course.dataInizio | date:'dd/MM/yyyy' }} – {{ course.dataFine | date:'dd/MM/yyyy' }}</p>
          <p class="muted">Fino a {{ course.maxPartecipanti }} partecipanti</p>
          <a mat-button routerLink="/login">Accedi per prenotare</a>
        </article>
      } @empty { @if (!loading() && !error()) { <p class="empty">Non ci sono corsi pubblicati al momento.</p> } }
    </div>
  `,
})
export class PublicPage {
  private readonly api = inject(Api);
  readonly courses = signal<Course[]>([]);
  readonly loading = signal(true);
  readonly error = signal('');
  constructor() { void this.load(); }
  async load(): Promise<void> {
    this.loading.set(true); this.error.set('');
    try { this.courses.set(await this.api.get<Course[]>('pubblico/corsi')); }
    catch (error) { this.error.set(errorMessage(error)); }
    finally { this.loading.set(false); }
  }
}
