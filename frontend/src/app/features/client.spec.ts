import { beforeEach, describe, expect, it, vi } from 'vitest';
import { TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { MatDialog } from '@angular/material/dialog';
import { of } from 'rxjs';
import { Api } from '../core/api';
import { Lesson, Subscription } from '../core/models';
import { ClientPage } from './client';

describe('Pannello cliente', () => {
  let page: ClientPage;
  const api = { get: vi.fn(async () => []), post: vi.fn(async () => ({})) };
  const future = '2099-06-10';
  const lesson: Lesson = { id: 2, corsoId: 1, dataLezione: future, oraInizio: '18:00:00', oraFine: '19:00:00',
    maxPartecipanti: 10, postiDisponibili: 2, istruttoreId: 3, annullata: false };
  const subscription: Subscription = { id: 1, utenteId: 1, tariffaAbbonamentoId: 1, stato: 'ATTIVO',
    dataInizio: '2099-01-01', dataFine: '2099-12-31', importoTotalePagato: 100, importoResiduo: 0 };
  beforeEach(async () => {
    api.get.mockClear(); api.post.mockClear();
    TestBed.configureTestingModule({ providers: [
      { provide: Api, useValue: api },
      { provide: ActivatedRoute, useValue: { snapshot: { data: { mode: 'lezioni' } } } },
      { provide: MatDialog, useValue: { open: () => ({ afterClosed: () => of(true) }) } },
    ] });
    page = TestBed.runInInjectionContext(() => new ClientPage());
    await page.load();
    page.subscriptions.set([subscription]); page.lessons.set([lesson]);
  });
  it('richiede un abbonamento valido alla data, non solo uno stato attivo', () => {
    expect(page.bookingReason(lesson)).toBe('');
    page.subscriptions.set([{ ...subscription, dataFine: '2099-06-09' }]);
    expect(page.bookingReason(lesson)).toContain('Nessun abbonamento');
    page.subscriptions.set([{ ...subscription, stato: 'SOSPESO' }]);
    expect(page.bookingReason(lesson)).toContain('Nessun abbonamento');
  });
  it('blocca passato, annullamento, assenza istruttore, duplicati e capienza', () => {
    expect(page.bookingReason({ ...lesson, dataLezione: '2000-01-01' })).toContain('iniziata');
    expect(page.bookingReason({ ...lesson, annullata: true })).toContain('annullata');
    expect(page.bookingReason({ ...lesson, istruttoreId: null })).toContain('istruttore');
    expect(page.bookingReason({ ...lesson, postiDisponibili: 0 })).toContain('esauriti');
    page.bookings.set([{ id: 1, lezioneId: 2, utenteId: 1, stato: 'PRENOTATA', dataPrenotazione: '2099-01-01T12:00' }]);
    expect(page.bookingReason(lesson)).toContain('già una prenotazione');
  });
  it('invia solo ID lezione, non ID cliente o stato arbitrario', async () => {
    await page.book(lesson);
    expect(api.post).toHaveBeenCalledWith('prenotazioni-lezione', { lezioneId: 2 });
    expect(page.success()).toContain('confermata');
  });
  it('converte la data locale del calendario nel filtro ISO senza spostare il giorno', () => {
    page.lessons.set([
      { ...lesson, id: 1, dataLezione: '2026-03-08' },
      { ...lesson, id: 2, dataLezione: '2026-03-09' },
    ]);
    page.setFilterDate(new Date(2026, 2, 9));
    expect(page.fromDate()).toBe('2026-03-09');
    expect(page.filteredLessons().map(item => item.dataLezione)).toEqual(['2026-03-09']);
  });
  it('la cancellazione usa lo storico della propria prenotazione', () => {
    const booking = { id: 1, lezioneId: 10, utenteId: 1, stato: 'PRENOTATA' as const,
      dataPrenotazione: '2099-01-01T12:00', dataLezione: future, oraInizio: '18:00:00', nomeCorso: 'Yoga' };
    expect(page.canCancel(booking)).toBe(true);
    expect(page.bookingCourseName(booking)).toBe('Yoga');
    expect(page.canCancel({ ...booking, dataLezione: '2000-01-01' })).toBe(false);
  });
});
