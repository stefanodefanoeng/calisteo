import { Component, effect, inject, signal } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { Auth } from './core/auth';
import { errorMessage } from './core/api';
import { panel } from './core/models';

@Component({
  imports: [RouterOutlet, RouterLink, RouterLinkActive, MatToolbarModule, MatButtonModule],
  selector: 'app-root',
  template: `
    <a class="skip-link" href="#contenuto">Vai al contenuto</a>
    <mat-toolbar class="toolbar">
      <a class="brand" routerLink="/">CALISTEO <small>Allenati. Cresci. Insieme.</small></a>
      <span class="spacer"></span>
      @if (auth.user(); as user) {
        <span class="user-name">{{ user.nome }} · {{ user.ruolo }}</span>
        <a mat-button [routerLink]="panel(user.ruolo)">Il mio pannello</a>
        <a mat-button routerLink="/profilo">Profilo</a>
        <button mat-button (click)="logout()" [disabled]="busy()">Esci</button>
      } @else {
        <a mat-button routerLink="/login">Accedi</a>
        <a mat-flat-button routerLink="/registrazione">Iscriviti</a>
      }
    </mat-toolbar>
    @if (auth.user(); as user) {
      <nav class="navigation" aria-label="Navigazione area riservata">
        <a [routerLink]="panel(user.ruolo)" routerLinkActive="active" [routerLinkActiveOptions]="{exact:true}">Riepilogo</a>
        @if (user.ruolo === 'AMMINISTRATORE') {
          <a routerLink="/admin/clienti" routerLinkActive="active">Clienti</a>
          <a routerLink="/admin/istruttori" routerLinkActive="active">Istruttori</a>
          <a routerLink="/admin/amministratori" routerLinkActive="active">Amministratori</a>
          <a routerLink="/admin/tariffe" routerLinkActive="active">Tariffe</a>
          <a routerLink="/admin/abbonamenti" routerLinkActive="active">Abbonamenti</a>
          <a routerLink="/admin/pagamenti" routerLinkActive="active">Pagamenti</a>
          <a routerLink="/admin/prenotazioni" routerLinkActive="active">Prenotazioni</a>
          <a routerLink="/admin/schede" routerLinkActive="active">Schede</a>
          <a routerLink="/admin/esercizi" routerLinkActive="active">Esercizi</a>
          <a routerLink="/admin/da-assegnare" routerLinkActive="active">Da assegnare</a>
        }
        @if (user.ruolo === 'ISTRUTTORE') {
          <a routerLink="/istruttore/corsi" routerLinkActive="active">Corsi</a>
          <a routerLink="/istruttore/lezioni" routerLinkActive="active">Lezioni</a>
          <a routerLink="/istruttore/prenotazioni" routerLinkActive="active">Prenotazioni</a>
          <a routerLink="/istruttore/da-assegnare" routerLinkActive="active">Da assegnare</a>
          <a routerLink="/istruttore/disponibili" routerLinkActive="active">Subentri</a>
          <a routerLink="/istruttore/schede" routerLinkActive="active">Schede</a>
          <a routerLink="/istruttore/esercizi" routerLinkActive="active">Catalogo esercizi</a>
        }
        @if (user.ruolo === 'CLIENTE') {
          <a routerLink="/cliente/lezioni" routerLinkActive="active">Lezioni</a>
          <a routerLink="/cliente/prenotazioni" routerLinkActive="active">Prenotazioni</a>
          <a routerLink="/cliente/abbonamenti" routerLinkActive="active">Abbonamenti</a>
          <a routerLink="/cliente/scheda" routerLinkActive="active">La mia scheda</a>
        }
      </nav>
    }
    <main id="contenuto" tabindex="-1">
      @if (error()) {
        <div class="error" role="alert">{{ error() }} <button mat-button (click)="initialize()">Riprova</button></div>
      }
      <router-outlet />
    </main>
    <footer>Calisteo · Il tuo spazio per il movimento</footer>
  `,
})
export class App {
  readonly auth = inject(Auth);
  readonly panel = panel;
  readonly error = signal('');
  readonly busy = signal(false);
  constructor() {
    effect(() => { if (this.auth.ready()) this.error.set(''); });
    void this.initialize();
  }
  async initialize(): Promise<void> {
    this.error.set('');
    try { await this.auth.initialize(); } catch (error) { this.error.set(errorMessage(error)); }
  }
  async logout(): Promise<void> {
    this.busy.set(true);
    this.error.set('');
    try { await this.auth.logout(); } catch (error) { this.error.set(errorMessage(error)); }
    finally { this.busy.set(false); }
  }
}
