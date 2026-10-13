import { beforeEach, describe, expect, it, vi } from 'vitest';
import { TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { MatDialog } from '@angular/material/dialog';
import { Api } from '../core/api';
import { ResourcePage } from './resource';

describe('Form gestionali', () => {
  const api = { get: vi.fn(async () => []), post: vi.fn(async () => ({})), put: vi.fn(async () => ({})) };
  beforeEach(() => { vi.clearAllMocks(); });
  async function page(resource: string): Promise<ResourcePage> {
    TestBed.configureTestingModule({ providers: [
      { provide: Api, useValue: api },
      { provide: MatDialog, useValue: {} },
      { provide: ActivatedRoute, useValue: {
        snapshot: { data: { resource }, paramMap: new Map([['id', '42']]) },
      } },
    ] });
    const page = TestBed.runInInjectionContext(() => new ResourcePage());
    await page.load();
    return page;
  }
  it('modificare anagrafica non richiede né invia password', async () => {
    const p = await page('clienti');
    p.edit({ id: 1, nome: 'Mario', cognome: 'Rossi', email: 'mario@example.com', stato: 'ATTIVO', dataRegistrazione: '2026-01-01' });
    expect(p.form.contains('password')).toBe(false);
    await p.save();
    expect(api.put).toHaveBeenCalledWith('utenti/1', {
      nome: 'Mario', cognome: 'Rossi', email: 'mario@example.com', stato: 'ATTIVO', dataRegistrazione: '2026-01-01', ruolo: 'CLIENTE',
    });
  });
  it('nuova scheda nasce non attiva e non dichiara un autore arbitrario', async () => {
    const p = await page('schede');
    p.edit();
    expect(p.form.getRawValue()['attiva']).toBe(false);
    expect(p.form.contains('istruttoreId')).toBe(false);
    p.form.controls['titolo'].setValue('Bozza');
    await p.save();
    expect(api.post).toHaveBeenCalledWith('schede-allenamento', expect.objectContaining({
      titolo: 'Bozza', attiva: false, utenteId: null,
    }));
  });
  it('una prescrizione resta legata alla scheda selezionata', async () => {
    const p = await page('prescrizioni');
    p.edit(); p.form.controls['esercizioId'].setValue(7);
    await p.save();
    expect(api.post).toHaveBeenCalledWith('allenamento-esercizi', expect.objectContaining({ schedaAllenamentoId: 42, esercizioId: 7 }));
  });
  it('capienza valida e corso non modificabile sulle lezioni esistenti', async () => {
    const p = await page('lezioni');
    p.edit({ id: 1, corsoId: 9, dataLezione: '2099-01-01', oraInizio: '18:00:00', oraFine: '19:00:00', maxPartecipanti: 10, annullata: false });
    expect(p.form.controls['corsoId'].disabled).toBe(true);
    expect(p.form.getRawValue()['corsoId']).toBe(9);
    p.form.controls['maxPartecipanti'].setValue(0);
    expect(p.form.invalid).toBe(true);
  });
});
