import { HttpBackend, HttpClient, HttpErrorResponse } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { AuthResponse, panel, User } from './models';

@Injectable({ providedIn: 'root' })
export class Auth {
  // A separate client prevents recursive interception while refreshing.
  private readonly http = new HttpClient(inject(HttpBackend));
  private readonly router = inject(Router);
  readonly user = signal<User | null>(null);
  readonly token = signal<string | null>(null);
  readonly ready = signal(false);
  private refreshRequest: Promise<boolean> | null = null;
  private initialized: Promise<void> | null = null;
  private generation = 0;

  initialize(): Promise<void> {
    this.initialized ??= this.refresh().then(() => { this.ready.set(true); }).catch((error: unknown) => {
      this.initialized = null;
      throw error;
    });
    return this.initialized;
  }

  private async csrf(): Promise<string> {
    await firstValueFrom(this.http.get('/api/auth/csrf', { withCredentials: true }));
    const cookie = document.cookie.split('; ').find(c => c.startsWith('XSRF-TOKEN='));
    if (!cookie) throw new Error('Protezione CSRF non disponibile. Ricarica la pagina.');
    return decodeURIComponent(cookie.slice('XSRF-TOKEN='.length));
  }

  private async send<T>(operation: string, body: unknown): Promise<T> {
    const csrf = await this.csrf();
    return firstValueFrom(this.http.post<T>('/api/auth/' + operation, body, {
      withCredentials: true, headers: { 'X-XSRF-TOKEN': csrf },
    }));
  }

  private accept(response: AuthResponse): void {
    this.token.set(response.accessToken);
    this.user.set(response.utente);
    this.ready.set(true);
  }

  async login(email: string, password: string): Promise<void> {
    ++this.generation;
    if (this.refreshRequest) await this.refreshRequest;
    this.accept(await this.send<AuthResponse>('login', { email, password }));
  }

  async register(body: { nome: string; cognome: string; email: string; password: string }): Promise<void> {
    ++this.generation;
    if (this.refreshRequest) await this.refreshRequest;
    this.accept(await this.send<AuthResponse>('register', body));
  }

  refresh(): Promise<boolean> {
    if (this.refreshRequest) return this.refreshRequest;
    const generation = this.generation;
    this.refreshRequest = this.send<AuthResponse>('refresh', {}).then(response => {
      if (generation !== this.generation) return false;
      this.accept(response);
      return true;
    }).catch((error: unknown) => {
      if (generation === this.generation) this.clear();
      if (error instanceof HttpErrorResponse && error.status === 401) return false;
      throw error;
    }).finally(() => { this.refreshRequest = null; });
    return this.refreshRequest;
  }

  clear(): void { this.token.set(null); this.user.set(null); }

  async logout(): Promise<void> {
    ++this.generation;
    if (this.refreshRequest) await this.refreshRequest;
    await this.send<void>('logout', {});
    this.clear();
    await this.router.navigateByUrl('/login');
  }

  async changePassword(passwordAttuale: string, nuovaPassword: string): Promise<void> {
    if (this.refreshRequest) await this.refreshRequest;
    const csrf = await this.csrf();
    const token = this.token();
    await firstValueFrom(this.http.post<void>('/api/auth/password', { passwordAttuale, nuovaPassword }, {
      withCredentials: true,
      headers: { 'X-XSRF-TOKEN': csrf, ...(token ? { Authorization: `Bearer ${token}` } : {}) },
    }));
    ++this.generation;
    this.clear();
    await this.router.navigateByUrl('/login?password=changed');
  }

  async navigateHome(): Promise<void> {
    const user = this.user();
    await this.router.navigateByUrl(user ? panel(user.ruolo) : '/');
  }
}
