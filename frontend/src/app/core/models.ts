export type Role = 'AMMINISTRATORE' | 'ISTRUTTORE' | 'CLIENTE';
export interface User {
  id: number;
  nome: string;
  cognome: string;
  email: string;
  ruolo: Role;
  stato: 'ATTIVO' | 'IN_SCADENZA' | 'SCADUTO' | 'SOSPESO';
  dataRegistrazione: string;
}
export interface AuthResponse { accessToken: string; utente: User; }
export interface Course {
  id: number;
  nome: string;
  descrizione: string | null;
  maxPartecipanti: number;
  dataInizio: string;
  dataFine: string;
  oraInizio: string;
  oraFine: string;
  giorniSettimana: string[];
}
export interface Lesson {
  id: number;
  corsoId: number;
  dataLezione: string;
  oraInizio: string;
  oraFine: string;
  maxPartecipanti: number;
  postiDisponibili: number;
  istruttoreId: number | null;
  annullata: boolean;
  nomeCorso?: string;
}
export interface Booking {
  id: number;
  lezioneId: number;
  utenteId: number;
  stato: 'PRENOTATA' | 'CANCELLATA' | 'PRESENTE' | 'ASSENTE';
  dataPrenotazione: string;
  dataLezione?: string;
  oraInizio?: string;
  oraFine?: string;
  corsoId?: number;
  nomeCorso?: string;
}
export interface Subscription {
  id: number;
  utenteId: number;
  tariffaAbbonamentoId: number;
  dataInizio: string;
  dataFine: string;
  stato: string;
  importoTotalePagato: number;
  importoResiduo: number;
}
export interface Sheet {
  id: number;
  titolo: string;
  descrizione: string | null;
  dataCreazione: string;
  attiva: boolean;
  utenteId: number | null;
  istruttoreId: number;
}
export interface Exercise { id: number; nome: string; descrizione: string | null; gruppoMuscolare: string; }
export interface Prescription {
  id: number;
  schedaAllenamentoId: number;
  esercizioId: number;
  ordine: number;
  serie: number;
  ripetizioni: number;
  recuperoSecondi: number;
  note: string | null;
}
export interface Selector { id: number; nome: string; cognome?: string; }
export function panel(role: Role): string {
  return role === 'AMMINISTRATORE' ? '/admin' : role === 'ISTRUTTORE' ? '/istruttore' : '/cliente';
}
