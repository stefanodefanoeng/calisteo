import { beforeEach, describe, expect, it, vi } from 'vitest';
import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, provideRouter, Router } from '@angular/router';
import { Auth } from './auth';
import { roleGuard } from './auth.guard';
import { User } from './models';

describe('Guard delle aree', () => {
  let current: User | null = null;
  beforeEach(() => {
    current = null;
    TestBed.configureTestingModule({ providers: [provideRouter([]), {
      provide: Auth, useValue: { initialize: vi.fn(async () => {}), user: () => current },
    }] });
  });
  async function run(): Promise<string> {
    const route = new ActivatedRouteSnapshot(); route.data = { roles: ['ISTRUTTORE'] };
    const result = await TestBed.runInInjectionContext(() => roleGuard(route, TestBed.inject(Router).routerState.snapshot));
    return String(result);
  }
  it('un visitatore va al login', async () => { expect(await run()).toBe('/login'); });
  it('un ruolo diverso riceve accesso negato', async () => {
    current = { id: 1, nome: 'Anna', cognome: 'Test', email: 'anna@example.com', ruolo: 'CLIENTE', stato: 'ATTIVO', dataRegistrazione: '2026-01-01' };
    expect(await run()).toBe('/accesso-negato');
  });
  it('l’istruttore può aprire il proprio pannello', async () => {
    current = { id: 1, nome: 'Anna', cognome: 'Test', email: 'anna@example.com', ruolo: 'ISTRUTTORE', stato: 'ATTIVO', dataRegistrazione: '2026-01-01' };
    expect(await run()).toBe('true');
  });
});
