import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { Api, errorMessage } from '../core/api';
import { Auth } from '../core/auth';
import { Row } from './resource.config';

interface Metric { label: string; count: number; path: string; }
@Component({
  imports: [RouterLink, MatButtonModule, MatProgressBarModule],
  template: `
    <section class="hero"><h1>Ciao, {{ auth.user()?.nome }}.</h1>
      <p>{{ auth.user()?.ruolo === 'AMMINISTRATORE' ? 'Gestisci la palestra e segui gli abbonamenti dei tuoi clienti.' :
        auth.user()?.ruolo === 'ISTRUTTORE' ? 'Organizza i tuoi corsi e accompagna i clienti nel loro percorso.' :
        'Il tuo allenamento, le tue lezioni e i tuoi progressi in un unico posto.' }}</p>
    </section>
    @if (loading()) { <mat-progress-bar mode="indeterminate" /> }
    @if (error()) { <div class="error" role="alert">{{ error() }} <button mat-button (click)="load()">Riprova</button></div> }
    <div class="cards">@for (metric of metrics(); track metric.path) {
      <article class="card"><h2>{{ metric.label }}</h2><p class="metric">{{ metric.count }}</p>
        <a mat-button [routerLink]="metric.path">Apri {{ metric.label.toLowerCase() }}</a></article>
    }</div>
    @if (auth.user()?.ruolo === 'CLIENTE') {
      <p class="actions"><a mat-flat-button routerLink="/cliente/lezioni">Prenota una lezione</a>
        <a mat-button routerLink="/profilo">I miei dati</a></p>
    }
  `,
})
export class DashboardPage {
  readonly auth = inject(Auth);
  private readonly api = inject(Api);
  readonly metrics = signal<Metric[]>([]);
  readonly loading = signal(true);
  readonly error = signal('');
  constructor() { void this.load(); }
  async load(): Promise<void> {
    this.loading.set(true); this.error.set('');
    try {
      const role = this.auth.user()?.ruolo;
      if (role === 'AMMINISTRATORE') {
        const [users, subscriptions, payments] = await Promise.all([
          this.api.get<Row[]>('utenti'), this.api.get<Row[]>('abbonamenti'), this.api.get<Row[]>('pagamenti'),
        ]);
        this.metrics.set([
          { label: 'Clienti', count: users.filter(u => u['ruolo'] === 'CLIENTE').length, path: '/admin/clienti' },
          { label: 'Istruttori', count: users.filter(u => u['ruolo'] === 'ISTRUTTORE').length, path: '/admin/istruttori' },
          { label: 'Abbonamenti attivi', count: subscriptions.filter(s => s['stato'] === 'ATTIVO').length, path: '/admin/abbonamenti' },
          { label: 'Pagamenti registrati', count: payments.length, path: '/admin/pagamenti' },
        ]);
      } else if (role === 'ISTRUTTORE') {
        const [courses, lessons, sheets] = await Promise.all([
          this.api.get<Row[]>('corsi'), this.api.get<Row[]>('lezioni'), this.api.get<Row[]>('schede-allenamento'),
        ]);
        this.metrics.set([
          { label: 'I miei corsi', count: courses.length, path: '/istruttore/corsi' },
          { label: 'Le mie lezioni', count: lessons.length, path: '/istruttore/lezioni' },
          { label: 'Le mie schede', count: sheets.length, path: '/istruttore/schede' },
        ]);
      } else {
        const [subscriptions, bookings, sheets] = await Promise.all([
          this.api.get<Row[]>('profilo/abbonamenti'), this.api.get<Row[]>('profilo/prenotazioni'), this.api.get<Row[]>('profilo/schede'),
        ]);
        this.metrics.set([
          { label: 'Abbonamenti attivi', count: subscriptions.filter(s => s['stato'] === 'ATTIVO').length, path: '/cliente/abbonamenti' },
          { label: 'Prenotazioni', count: bookings.filter(b => b['stato'] === 'PRENOTATA').length, path: '/cliente/prenotazioni' },
          { label: 'Schede assegnate', count: sheets.length, path: '/cliente/scheda' },
        ]);
      }
    } catch (error) { this.error.set(errorMessage(error)); }
    finally { this.loading.set(false); }
  }
}
