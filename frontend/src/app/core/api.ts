import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class Api {
  private readonly http = inject(HttpClient);
  get<T>(path: string): Promise<T> { return firstValueFrom(this.http.get<T>('/api/' + path)); }
  post<T>(path: string, body: unknown): Promise<T> {
    return firstValueFrom(this.http.post<T>('/api/' + path, body));
  }
  put<T>(path: string, body: unknown): Promise<T> {
    return firstValueFrom(this.http.put<T>('/api/' + path, body));
  }
  delete(path: string): Promise<void> { return firstValueFrom(this.http.delete<void>('/api/' + path)); }
}

export function errorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 0) return 'Impossibile contattare il server. Controlla la connessione e riprova.';
    if (error.status === 401) return 'Accesso scaduto o credenziali non valide. Accedi nuovamente.';
    if (error.status === 403) return 'Non hai il permesso per questa operazione.';
    if (error.status === 429) return 'Troppi tentativi. Attendi prima di riprovare.';
    const body: unknown = error.error;
    if (typeof body === 'object' && body !== null) {
      const message: unknown = Reflect.get(body, 'message');
      const validation: unknown = Reflect.get(body, 'validationErrors');
      if (typeof validation === 'object' && validation !== null) {
        return Object.values(validation).filter((v): v is string => typeof v === 'string').join('. ');
      }
      if (typeof message === 'string') return message;
    }
    return `Operazione non riuscita (HTTP ${error.status}). Riprova o contatta la palestra.`;
  }
  return error instanceof Error ? error.message : 'Operazione non riuscita.';
}
