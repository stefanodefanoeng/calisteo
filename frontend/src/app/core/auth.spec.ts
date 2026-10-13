import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter, Router } from '@angular/router';
import { Auth } from './auth';
import { User } from './models';

const user: User = { id: 1, nome: 'Anna', cognome: 'Test', email: 'anna@example.com',
  ruolo: 'CLIENTE', stato: 'ATTIVO', dataRegistrazione: '2026-01-01' };

describe('Auth store', () => {
  let auth: Auth;
  let http: HttpTestingController;
  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])] });
    auth = TestBed.inject(Auth); http = TestBed.inject(HttpTestingController);
    document.cookie = 'XSRF-TOKEN=test-csrf; path=/';
    vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
  });
  afterEach(() => { http.verify(); document.cookie = 'XSRF-TOKEN=; max-age=0; path=/'; });

  async function csrf(): Promise<void> {
    http.expectOne('/api/auth/csrf').flush({});
    await Promise.resolve();
  }
  it('login conserva token soltanto in memoria e invia CSRF', async () => {
    const local = vi.spyOn(Storage.prototype, 'setItem');
    const result = auth.login(user.email, 'password123');
    await csrf();
    const request = http.expectOne('/api/auth/login');
    expect(request.request.headers.get('X-XSRF-TOKEN')).toBe('test-csrf');
    expect(request.request.withCredentials).toBe(true);
    request.flush({ accessToken: 'access', utente: user });
    await result;
    expect(auth.user()).toEqual(user);
    expect(auth.token()).toBe('access');
    expect(local).not.toHaveBeenCalled();
    local.mockRestore();
  });
  it('la registrazione non invia un ruolo selezionabile', async () => {
    const result = auth.register({ nome: 'Anna', cognome: 'Test', email: user.email, password: 'password123' });
    await csrf();
    const request = http.expectOne('/api/auth/register');
    expect(request.request.body.ruolo).toBeUndefined();
    request.flush({ accessToken: 'access', utente: user });
    await result;
    expect(auth.user()?.ruolo).toBe('CLIENTE');
  });
  it('serializza due refresh simultanei', async () => {
    const first = auth.refresh(); const second = auth.refresh();
    expect(first).toBe(second);
    await csrf();
    http.expectOne('/api/auth/refresh').flush({ accessToken: 'fresh', utente: user });
    await expect(first).resolves.toBe(true);
    expect(auth.token()).toBe('fresh');
  });
  it('attende il refresh in corso prima del login per non sovrascrivere i cookie di sessione', async () => {
    const refresh = auth.refresh();
    await csrf();
    const login = auth.login(user.email, 'password123');
    http.expectNone('/api/auth/login');
    http.expectOne('/api/auth/refresh').flush({ accessToken: 'stale', utente: user });
    await refresh;
    expect(auth.token()).toBeNull();
    await Promise.resolve();
    await csrf();
    http.expectOne('/api/auth/login').flush({ accessToken: 'login', utente: user });
    await login;
    expect(auth.token()).toBe('login');
  });
  it('refresh 401 rimuove la sessione, errori rete non sono trattati come successo', async () => {
    auth.token.set('old'); auth.user.set(user);
    const first = auth.refresh(); await csrf();
    http.expectOne('/api/auth/refresh').flush({}, { status: 401, statusText: 'Unauthorized' });
    await expect(first).resolves.toBe(false); expect(auth.user()).toBeNull();
    const second = auth.refresh(); await csrf();
    http.expectOne('/api/auth/refresh').error(new ProgressEvent('error'));
    await expect(second).rejects.toBeDefined();
  });
  it('logout fallito non comunica una falsa revoca', async () => {
    auth.token.set('old'); auth.user.set(user);
    const result = auth.logout(); await csrf();
    http.expectOne('/api/auth/logout').error(new ProgressEvent('error'));
    await expect(result).rejects.toBeDefined();
    expect(auth.user()).toEqual(user);
  });
  it('logout riuscito elimina lo stato e naviga al login', async () => {
    auth.token.set('old'); auth.user.set(user);
    const result = auth.logout(); await csrf();
    http.expectOne('/api/auth/logout').flush(null);
    await result;
    expect(auth.token()).toBeNull(); expect(auth.user()).toBeNull();
    expect(TestBed.inject(Router).navigateByUrl).toHaveBeenCalledWith('/login');
  });
});
