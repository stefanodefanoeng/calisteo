import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { Api, errorMessage } from '../core/api';
import { Auth } from '../core/auth';
import { User } from '../core/models';

@Component({
  imports: [ReactiveFormsModule, DatePipe, MatButtonModule, MatFormFieldModule, MatInputModule, MatProgressBarModule],
  template: `
    <h1>Il mio profilo</h1>
    @if (loading()) { <mat-progress-bar mode="indeterminate" /> }
    @if (error()) { <p class="error" role="alert">{{ error() }}</p> }
    @if (success()) { <p class="success" role="status">{{ success() }}</p> }
    @if (user(); as current) {
      <div class="cards">
        <section class="card">
          <h2>Dati personali</h2>
          <p>{{ current.email }}<br><span class="badge">{{ current.ruolo }}</span></p>
          <p>Stato: {{ current.stato }} · Registrato il {{ current.dataRegistrazione | date:'dd/MM/yyyy' }}</p>
          <form [formGroup]="profile" (ngSubmit)="save()">
            <div class="form-grid">
              <mat-form-field><mat-label>Nome</mat-label><input matInput formControlName="nome" autocomplete="given-name" /><mat-error>Nome obbligatorio</mat-error></mat-form-field>
              <mat-form-field><mat-label>Cognome</mat-label><input matInput formControlName="cognome" autocomplete="family-name" /><mat-error>Cognome obbligatorio</mat-error></mat-form-field>
            </div>
            <button mat-flat-button [disabled]="busy()" type="submit">Salva dati</button>
          </form>
          <p class="muted">Per cambiare email o stato contatta l’amministratore.</p>
        </section>
        <section class="card">
          <h2>Cambia password</h2><p>Il cambio revoca gli accessi precedenti e richiede un nuovo login.</p>
          <form [formGroup]="password" (ngSubmit)="changePassword()">
            <div class="form-grid">
              <mat-form-field><mat-label>Password attuale</mat-label><input matInput type="password" formControlName="current" autocomplete="current-password" /></mat-form-field>
              <mat-form-field><mat-label>Nuova password</mat-label><input matInput type="password" formControlName="new" autocomplete="new-password" /><mat-hint>Almeno 8 caratteri, massimo 72 byte</mat-hint></mat-form-field>
              <mat-form-field><mat-label>Conferma nuova password</mat-label><input matInput type="password" formControlName="confirmation" autocomplete="new-password" /></mat-form-field>
            </div>
            <button mat-flat-button [disabled]="busy()" type="submit">Aggiorna password</button>
          </form>
        </section>
      </div>
    }
  `,
})
export class ProfilePage {
  private readonly api = inject(Api);
  private readonly auth = inject(Auth);
  private readonly fb = inject(FormBuilder);
  readonly user = signal<User | null>(null);
  readonly loading = signal(true);
  readonly busy = signal(false);
  readonly error = signal('');
  readonly success = signal('');
  readonly profile = this.fb.nonNullable.group({
    nome: ['', [Validators.required, Validators.maxLength(100)]],
    cognome: ['', [Validators.required, Validators.maxLength(100)]],
  });
  readonly password = this.fb.nonNullable.group({
    current: ['', Validators.required],
    new: ['', [Validators.required, Validators.minLength(8)]],
    confirmation: ['', Validators.required],
  });
  constructor() { void this.load(); }
  private async load(): Promise<void> {
    try {
      const user = await this.api.get<User>('profilo');
      this.user.set(user); this.profile.patchValue(user);
    } catch (error) { this.error.set(errorMessage(error)); }
    finally { this.loading.set(false); }
  }
  async save(): Promise<void> {
    this.profile.markAllAsTouched();
    if (this.profile.invalid || this.busy()) return;
    this.busy.set(true); this.error.set(''); this.success.set('');
    try {
      const raw = this.profile.getRawValue();
      const user = await this.api.put<User>('profilo', { nome: raw.nome.trim(), cognome: raw.cognome.trim() });
      this.user.set(user); this.auth.user.set(user); this.success.set('Dati personali aggiornati.');
    } catch (error) { this.error.set(errorMessage(error)); }
    finally { this.busy.set(false); }
  }
  async changePassword(): Promise<void> {
    this.password.markAllAsTouched();
    if (this.password.invalid || this.busy()) return;
    const value = this.password.getRawValue();
    if (value.new !== value.confirmation) { this.error.set('Le password non coincidono.'); return; }
    this.busy.set(true); this.error.set(''); this.success.set('');
    try { await this.auth.changePassword(value.current, value.new); }
    catch (error) { this.error.set(errorMessage(error)); }
    finally { this.busy.set(false); }
  }
}
