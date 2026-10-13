import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { Auth } from './auth';
import { authInterceptor } from './auth.interceptor';

describe('Bearer interceptor', () => {
  let http: HttpTestingController;
  let client: HttpClient;
  let auth: Auth;
  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [
      provideHttpClient(withInterceptors([authInterceptor])), provideHttpClientTesting(), provideRouter([]),
    ] });
    http = TestBed.inject(HttpTestingController); client = TestBed.inject(HttpClient); auth = TestBed.inject(Auth);
    auth.token.set('old');
  });
  afterEach(() => http.verify());
  it('non invia credenziali a URL esterni', async () => {
    const response = firstValueFrom(client.get('https://example.com/data'));
    const request = http.expectOne('https://example.com/data');
    expect(request.request.headers.has('Authorization')).toBe(false);
    request.flush({}); await response;
  });
  it('non esegue refresh né retry dopo 403 o conflitto', async () => {
    const refresh = vi.spyOn(auth, 'refresh');
    for (const status of [403, 409, 429]) {
      const response = firstValueFrom(client.post('/api/resource', {}));
      const request = http.expectOne('/api/resource');
      expect(request.request.headers.get('Authorization')).toBe('Bearer old');
      request.flush({}, { status, statusText: 'Denied' });
      await expect(response).rejects.toBeDefined();
    }
    expect(refresh).not.toHaveBeenCalled();
  });
  it('dopo 401 riprova una sola volta con il token nuovo', async () => {
    const refresh = vi.spyOn(auth, 'refresh').mockImplementation(async () => { auth.token.set('fresh'); return true; });
    const response = firstValueFrom(client.get('/api/resource'));
    http.expectOne('/api/resource').flush({}, { status: 401, statusText: 'Unauthorized' });
    await Promise.resolve();
    const retry = http.expectOne('/api/resource');
    expect(retry.request.headers.get('Authorization')).toBe('Bearer fresh');
    retry.flush({}, { status: 401, statusText: 'Unauthorized' });
    await expect(response).rejects.toBeDefined();
    expect(refresh).toHaveBeenCalledTimes(1);
  });
});
