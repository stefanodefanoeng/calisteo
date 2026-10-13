import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { Auth } from '../core/auth';
import { errorMessage } from '../core/api';

@Component({
  imports: [ReactiveFormsModule, RouterLink, MatButtonModule, MatFormFieldModule, MatInputModule],
  template: `
    <section class="card auth-card">
      <h1>{{ registration ? 'Crea il tuo account' : 'Bentornato' }}</h1>
      <p class="muted">{{ registration ? 'Registrazione cliente. L’abbonamento viene attivato dalla palestra.' : 'Accedi alla tua area personale.' }}</p>
      @if (passwordChanged) { <p class="success">Password aggiornata. Accedi con la nuova password.</p> }
      @if (error()) { <p class="error" role="alert">{{ error() }}</p> }
      <form [formGroup]="form" (ngSubmit)="submit()">
        @if (registration) {
          <mat-form-field><mat-label>Nome</mat-label><input matInput formControlName="nome" autocomplete="given-name" /></mat-form-field>
          <mat-form-field><mat-label>Cognome</mat-label><input matInput formControlName="cognome" autocomplete="family-name" /></mat-form-field>
        }
        <mat-form-field><mat-label>Email</mat-label><input matInput type="email" formControlName="email" autocomplete="username" />
          <mat-error>Inserisci un indirizzo email valido.</mat-error></mat-form-field>
        <mat-form-field><mat-label>Password</mat-label><input matInput type="password" formControlName="password"
          [autocomplete]="registration ? 'new-password' : 'current-password'" />
          <mat-error>{{ registration ? 'Usa almeno 8 caratteri e al massimo 72 byte.' : 'Inserisci la password.' }}</mat-error></mat-form-field>
        @if (registration) {
          <mat-form-field><mat-label>Conferma password</mat-label><input matInput type="password" formControlName="confirmation" autocomplete="new-password" /></mat-form-field>
        }
        <button mat-flat-button type="submit" [disabled]="busy()">{{ busy() ? 'Attendi…' : registration ? 'Registrati' : 'Accedi' }}</button>
      </form>
      <p><a [routerLink]="registration ? '/login' : '/registrazione'">{{ registration ? 'Hai già un account? Accedi' : 'Non hai un account? Registrati' }}</a></p>
      @if (!registration) { <p class="muted">Password dimenticata? Rivolgiti all’amministratore della palestra.</p> }
    </section>
  `,
})
export class LoginPage {
  private readonly auth = inject(Auth);
  private readonly route = inject(ActivatedRoute);
  readonly registration = this.route.snapshot.data['registration'] === true;
  readonly passwordChanged = this.route.snapshot.queryParamMap.get('password') === 'changed';
  readonly busy = signal(false);
  readonly error = signal('');
  readonly form = inject(FormBuilder).nonNullable.group({
    nome: ['', this.registration ? [Validators.required, Validators.maxLength(100)] : []],
    cognome: ['', this.registration ? [Validators.required, Validators.maxLength(100)] : []],
    email: ['', [Validators.required, Validators.email]],
    password: ['', this.registration ? [Validators.required, Validators.minLength(8),
      control => new TextEncoder().encode(String(control.value)).length > 72 ? { bytes: true } : null] : [Validators.required]],
    confirmation: ['', this.registration ? [Validators.required] : []],
  });
  async submit(): Promise<void> {
    this.form.markAllAsTouched();
    this.error.set('');
    if (this.form.invalid || this.busy()) return;
    const value = this.form.getRawValue();
    if (this.registration && value.password !== value.confirmation) {
      this.error.set('Le password non coincidono.'); return;
    }
    this.busy.set(true);
    try {
      if (this.registration) await this.auth.register({
        nome: value.nome.trim(), cognome: value.cognome.trim(), email: value.email.trim(), password: value.password,
      });
      else await this.auth.login(value.email.trim(), value.password);
      await this.auth.navigateHome();
    } catch (error) { this.error.set(errorMessage(error)); }
    finally { this.busy.set(false); }
  }
}
