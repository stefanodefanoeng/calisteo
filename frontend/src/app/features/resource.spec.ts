import { beforeEach, describe, expect, it, vi } from 'vitest';
import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { MatDialog } from '@angular/material/dialog';
import { Auth } from '../core/auth';
import { Role } from '../core/models';
import { Api } from '../core/api';
import { ResourcePage } from './resource';
import { resources, Row } from './resource.config';

describe('Form gestionali', () => {
  const api = { get: vi.fn(async (_endpoint: string) => [] as Row[]), post: vi.fn(async () => ({})), put: vi.fn(async () => ({})) };
  const currentRole = signal<Role>('AMMINISTRATORE');
  beforeEach(() => { vi.clearAllMocks(); currentRole.set('AMMINISTRATORE'); });
  async function page(resource: string): Promise<ResourcePage> {
    TestBed.configureTestingModule({ providers: [
      { provide: Api, useValue: api },
      { provide: Auth, useValue: { user: () => ({ ruolo: currentRole() }) } },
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
  it('propone l’ora corrente quando si crea un nuovo pagamento', async () => {
    vi.useFakeTimers();
    vi.setSystemTime(new Date(2026, 9, 16, 17, 48));
    try {
      const p = await page('pagamenti');
      p.edit();
      expect(p.form.controls['oraPagamento'].value).toBe('17:48');
    } finally {
      vi.useRealTimers();
    }
  });
  it('mostra i dettagli leggibili dell’abbonamento associato ai pagamenti', async () => {
    api.get.mockImplementation(async endpoint => ({
      pagamenti: [{ id: 9, abbonamentoId: 1 }],
      abbonamenti: [{ id: 1, utenteId: 2, tariffaAbbonamentoId: 3,
        dataInizio: '2026-08-17', dataFine: '2026-11-16', stato: 'ATTIVO' }],
      utenti: [{ id: 2, nome: 'Giulia', cognome: 'Ferrari' }],
      'tariffe-abbonamento': [{ id: 3, nome: 'Trimestrale Fitness' }],
    }[endpoint] ?? []));
    const p = await page('pagamenti');
    expect(p.referenceLabel('abbonamentoId', 1))
      .toBe('Giulia Ferrari · Trimestrale Fitness · 17 ago – 16 nov 2026 · Attivo');
  });
  it('mostra i dettagli audit espandibili solo agli amministratori nelle liste abilitate', async () => {
    const admin = await page('prenotazioni');
    expect(admin.showAuditDetails()).toBe(true);
    expect(admin.isAuditExpanded(9)).toBe(false);
    admin.toggleAudit(9);
    expect(admin.isAuditExpanded(9)).toBe(true);
    admin.toggleAudit(9);
    expect(admin.isAuditExpanded(9)).toBe(false);

    currentRole.set('ISTRUTTORE');
    expect(admin.showAuditDetails()).toBe(false);
    expect(resources['corsi'].auditDetails).not.toBe(true);
  });
  it('formatta i timestamp audit e mostra gli attori senza inventare valori nulli', async () => {
    const p = await page('pagamenti');
    const timestamp = '2026-10-18T17:24:35';
    expect(p.auditTimestamp(timestamp)).toBe(
      new Intl.DateTimeFormat('it-IT', { dateStyle: 'medium', timeStyle: 'short' })
        .format(new Date(2026, 9, 18, 17, 24, 35)),
    );
    expect(p.auditTimestamp(null)).toBe('—');
    expect(p.auditTimestamp('valore non valido')).toBe('valore non valido');
    expect(p.auditActor(12)).toBe('#12');
    expect(p.auditActor(null)).toBe('—');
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
