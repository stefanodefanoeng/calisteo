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
  it('visualizza le date come date locali e invia l’abbonamento in formato ISO', async () => {
    const p = await page('abbonamenti');
    p.edit({ id: 8, utenteId: 2, tariffaAbbonamentoId: 4, dataInizio: '2026-03-08',
      dataFine: '2026-11-01', stato: 'ATTIVO' });
    const start = p.form.controls['dataInizio'].value;
    expect(start).toBeInstanceOf(Date);
    expect((start as Date).getFullYear()).toBe(2026);
    expect((start as Date).getMonth()).toBe(2);
    expect((start as Date).getDate()).toBe(8);
    p.form.controls['dataInizio'].setValue(new Date(2026, 2, 9));
    await p.save();
    expect(api.put).toHaveBeenCalledWith('abbonamenti/8', expect.objectContaining({
      dataInizio: '2026-03-09', dataFine: '2026-11-01',
    }));
  });
  it('usa data e ora separate per i pagamenti e serializza i valori distintamente', async () => {
    const p = await page('pagamenti');
    p.references.set({ abbonamenti: [{ id: 3, utenteId: 2, tariffaAbbonamentoId: 7, dataFine: '2026-12-31' }] });
    p.edit({ id: 5, abbonamentoId: 3, importo: 20, dataPagamento: '2026-03-08',
      oraPagamento: '14:30:00', metodoPagamento: 'CARTA', note: '' });
    expect(p.form.controls['dataPagamento'].value).toBeInstanceOf(Date);
    expect(p.form.controls['oraPagamento'].value).toBe('14:30');
    p.form.controls['dataPagamento'].setValue(new Date(2026, 2, 9));
    p.form.controls['oraPagamento'].setValue('15:45');
    await p.save();
    expect(api.put).toHaveBeenCalledWith('pagamenti/5', expect.objectContaining({
      dataPagamento: '2026-03-09', oraPagamento: '15:45', tariffaAbbonamentoId: 7,
    }));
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
