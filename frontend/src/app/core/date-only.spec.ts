import { describe, expect, it } from 'vitest';
import { formatDateOnly, parseDateOnly } from './date-only';

describe('Conversione date civili', () => {
  it('mantiene lo stesso giorno tra ISO e data locale', () => {
    const date = parseDateOnly('2026-03-08');
    expect(date).toBeInstanceOf(Date);
    expect(date?.getFullYear()).toBe(2026);
    expect(date?.getMonth()).toBe(2);
    expect(date?.getDate()).toBe(8);
    expect(formatDateOnly(date)).toBe('2026-03-08');
  });

  it('rifiuta date ISO non valide e valori malformati', () => {
    expect(parseDateOnly('2026-02-30')).toBeNull();
    expect(parseDateOnly('08/03/2026')).toBeNull();
  });
});
