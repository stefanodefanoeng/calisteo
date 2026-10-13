import { describe, expect, it } from 'vitest';
import { HttpErrorResponse } from '@angular/common/http';
import { errorMessage } from './api';
import { panel } from './models';

describe('Messaggi API', () => {
  it('distingue rete, accesso e limite tentativi', () => {
    expect(errorMessage(new HttpErrorResponse({ status: 0 }))).toContain('connessione');
    expect(errorMessage(new HttpErrorResponse({ status: 401 }))).toContain('Accedi');
    expect(errorMessage(new HttpErrorResponse({ status: 403 }))).toContain('permesso');
    expect(errorMessage(new HttpErrorResponse({ status: 429 }))).toContain('Troppi tentativi');
  });
  it('espone validazione e conflitti senza falsi successi', () => {
    expect(errorMessage(new HttpErrorResponse({ status: 400, error: {
      validationErrors: { email: 'Email non valida', nome: 'Nome obbligatorio' },
    } }))).toBe('Email non valida. Nome obbligatorio');
    expect(errorMessage(new HttpErrorResponse({ status: 409, error: { message: 'Posti esauriti' } }))).toBe('Posti esauriti');
    expect(errorMessage(new HttpErrorResponse({ status: 500 }))).toContain('HTTP 500');
  });
  it('assegna il pannello corretto a ogni ruolo', () => {
    expect(panel('AMMINISTRATORE')).toBe('/admin');
    expect(panel('ISTRUTTORE')).toBe('/istruttore');
    expect(panel('CLIENTE')).toBe('/cliente');
  });
});
