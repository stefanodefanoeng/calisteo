export type FieldValue = string | number | boolean | string[] | Date | null;
export interface Row { id: number; [key: string]: unknown; }
export interface Field {
  key: string;
  label: string;
  type: 'text' | 'textarea' | 'email' | 'password' | 'number' | 'date' | 'datetime-local' | 'time' | 'boolean' | 'select' | 'multi';
  required?: boolean;
  min?: number;
  max?: number;
  step?: string;
  values?: string[];
  source?: string;
  role?: string;
  createOnly?: boolean;
}
export interface ResourceConfig {
  title: string;
  endpoint: string;
  fields: Field[];
  columns: { key: string; label: string; format?: 'date' | 'currency' | 'boolean' | 'time' | 'reference' }[];
  auditDetails?: boolean;
  referenceSources?: string[];
  role?: string;
  available?: boolean;
  sheet?: boolean;
  prescriptions?: boolean;
  deleteLabel?: string;
  deletionPreview?: boolean;
  deleteOnly?: boolean;
}
const text = (key: string, label: string, required = true): Field => ({ key, label, type: 'text', required, max: 255 });
const number = (key: string, label: string, min = 1): Field => ({ key, label, type: 'number', required: true, min });
const date = (key: string, label: string): Field => ({ key, label, type: 'date', required: true });
const ref = (key: string, label: string, source: string, required = true, role?: string): Field =>
  ({ key, label, type: 'select', source, required, role });
const states = ['ATTIVO', 'IN_SCADENZA', 'SCADUTO', 'SOSPESO'];
const user = (role: string, title: string): ResourceConfig => ({
  title, endpoint: 'utenti', role, deletionPreview: true, auditDetails: true,
  fields: [text('nome', 'Nome'), text('cognome', 'Cognome'),
    { key: 'email', label: 'Email', type: 'email', required: true },
    { key: 'password', label: 'Password iniziale (8–72 byte)', type: 'password', required: true, createOnly: true },
    { key: 'stato', label: 'Stato', type: 'select', values: states, required: true },
    date('dataRegistrazione', 'Data registrazione')],
  columns: [{ key: 'nome', label: 'Nome' }, { key: 'cognome', label: 'Cognome' },
    { key: 'email', label: 'Email' }, { key: 'stato', label: 'Stato' }],
});
export const resources: Record<string, ResourceConfig> = {
  clienti: user('CLIENTE', 'Clienti'),
  istruttori: user('ISTRUTTORE', 'Istruttori'),
  amministratori: { ...user('AMMINISTRATORE', 'Amministratori'), deleteOnly: true },
  tariffe: {
    title: 'Tariffe abbonamento', endpoint: 'tariffe-abbonamento', deletionPreview: true, auditDetails: true,
    fields: [text('nome', 'Nome'), { key: 'descrizione', label: 'Descrizione', type: 'textarea', max: 2000 },
      number('durataMesi', 'Durata in mesi'), { ...number('prezzo', 'Prezzo (€)', 0.01), step: '0.01' },
      { key: 'attiva', label: 'Disponibile per nuovi abbonamenti', type: 'boolean' }],
    columns: [{ key: 'nome', label: 'Nome' }, { key: 'durataMesi', label: 'Mesi' },
      { key: 'prezzo', label: 'Prezzo', format: 'currency' }, { key: 'attiva', label: 'Disponibile', format: 'boolean' }],
  },
  abbonamenti: {
    title: 'Abbonamenti', endpoint: 'abbonamenti', deletionPreview: true, auditDetails: true,
    fields: [ref('utenteId', 'Cliente', 'utenti', true, 'CLIENTE'),
      ref('tariffaAbbonamentoId', 'Tariffa', 'tariffe-abbonamento'),
      date('dataInizio', 'Inizio'), date('dataFine', 'Fine'),
      { key: 'stato', label: 'Stato', type: 'select', values: ['ATTIVO', 'SOSPESO', 'SCADUTO'], required: true }],
    columns: [{ key: 'utenteId', label: 'Cliente', format: 'reference' },
      { key: 'dataInizio', label: 'Inizio', format: 'date' }, { key: 'dataFine', label: 'Fine', format: 'date' },
      { key: 'stato', label: 'Stato' }, { key: 'importoTotalePagato', label: 'Pagato', format: 'currency' },
      { key: 'importoResiduo', label: 'Residuo', format: 'currency' }],
  },
  pagamenti: {
    title: 'Pagamenti', endpoint: 'pagamenti', auditDetails: true,
    referenceSources: ['utenti', 'tariffe-abbonamento'],
    fields: [ref('abbonamentoId', 'Abbonamento', 'abbonamenti'),
      { ...number('importo', 'Importo (€)', 0.01), step: '0.01' },
      date('dataPagamento', 'Data pagamento'),
      { key: 'oraPagamento', label: 'Ora pagamento', type: 'time', required: true },
      { key: 'metodoPagamento', label: 'Metodo', type: 'select', values: ['CONTANTI', 'CARTA', 'BONIFICO'], required: true },
      { key: 'note', label: 'Note', type: 'textarea', max: 2000 }],
    columns: [{ key: 'abbonamentoId', label: 'Abbonamento', format: 'reference' },
      { key: 'importo', label: 'Importo', format: 'currency' }, { key: 'dataPagamento', label: 'Data', format: 'date' },
      { key: 'oraPagamento', label: 'Ora', format: 'time' },
      { key: 'metodoPagamento', label: 'Metodo' }, { key: 'note', label: 'Note' }],
  },
  prenotazioni: {
    title: 'Prenotazioni', endpoint: 'prenotazioni-lezione', deletionPreview: true, deleteOnly: true, auditDetails: true,
    fields: [],
    columns: [{ key: 'utenteId', label: 'Cliente' }, { key: 'nomeCorso', label: 'Corso' },
      { key: 'dataLezione', label: 'Lezione', format: 'date' },
      { key: 'oraInizio', label: 'Ora', format: 'time' }, { key: 'stato', label: 'Stato' }],
  },
  corsi: {
    title: 'I miei corsi', endpoint: 'corsi',
    fields: [text('nome', 'Nome'), { key: 'descrizione', label: 'Descrizione', type: 'textarea', max: 2000 },
      { ...number('maxPartecipanti', 'Capienza'), max: 1000 }, date('dataInizio', 'Inizio'), date('dataFine', 'Fine'),
      { key: 'oraInizio', label: 'Ora inizio', type: 'time', required: true },
      { key: 'oraFine', label: 'Ora fine', type: 'time', required: true },
      { key: 'giorniSettimana', label: 'Giorni', type: 'multi', required: true,
        values: ['LUNEDI', 'MARTEDI', 'MERCOLEDI', 'GIOVEDI', 'VENERDI', 'SABATO', 'DOMENICA'] },
      { key: 'attivo', label: 'Corso attivo', type: 'boolean' }],
    columns: [{ key: 'nome', label: 'Nome' }, { key: 'giorniSettimana', label: 'Giorni' },
      { key: 'oraInizio', label: 'Inizio', format: 'time' }, { key: 'oraFine', label: 'Fine', format: 'time' },
      { key: 'maxPartecipanti', label: 'Capienza' }, { key: 'attivo', label: 'Attivo', format: 'boolean' }],
  },
  lezioni: {
    title: 'Le mie lezioni', endpoint: 'lezioni',
    fields: [ref('corsoId', 'Corso', 'corsi'), date('dataLezione', 'Data'),
      { key: 'oraInizio', label: 'Ora inizio', type: 'time', required: true },
      { key: 'oraFine', label: 'Ora fine', type: 'time', required: true },
      { ...number('maxPartecipanti', 'Capienza'), max: 1000 },
      { key: 'annullata', label: 'Lezione annullata (diverso dalla rinuncia)', type: 'boolean' }],
    columns: [{ key: 'corsoId', label: 'Corso', format: 'reference' },
      { key: 'dataLezione', label: 'Data', format: 'date' }, { key: 'oraInizio', label: 'Ora', format: 'time' },
      { key: 'postiDisponibili', label: 'Posti disponibili' }, { key: 'annullata', label: 'Annullata', format: 'boolean' }],
  },
  disponibili: {
    title: 'Lezioni disponibili per subentro', endpoint: 'lezioni/disponibili', available: true,
    fields: [],
    columns: [{ key: 'corsoId', label: 'Corso' }, { key: 'dataLezione', label: 'Data', format: 'date' },
      { key: 'oraInizio', label: 'Ora', format: 'time' }, { key: 'maxPartecipanti', label: 'Capienza' }],
  },
  schede: {
    title: 'Le mie schede', endpoint: 'schede-allenamento', sheet: true, deletionPreview: true,
    fields: [text('titolo', 'Titolo'), { key: 'descrizione', label: 'Descrizione', type: 'textarea', max: 2000 },
      date('dataCreazione', 'Data creazione'), ref('utenteId', 'Cliente (vuoto per bozza)', 'utenti/selettore-clienti', false),
      { key: 'attiva', label: 'Scheda attiva (richiede un cliente)', type: 'boolean' }],
    columns: [{ key: 'titolo', label: 'Titolo' }, { key: 'utenteId', label: 'Cliente', format: 'reference' },
      { key: 'dataCreazione', label: 'Creata', format: 'date' }, { key: 'attiva', label: 'Attiva', format: 'boolean' }],
  },
  esercizi: {
    title: 'Catalogo esercizi', endpoint: 'esercizi', deletionPreview: true,
    fields: [text('nome', 'Nome'), text('gruppoMuscolare', 'Gruppo muscolare'),
      { key: 'descrizione', label: 'Descrizione', type: 'textarea', max: 2000 }],
    columns: [{ key: 'nome', label: 'Nome' }, { key: 'gruppoMuscolare', label: 'Gruppo' },
      { key: 'descrizione', label: 'Descrizione' }],
  },
  'esercizi-admin': {
    title: 'Catalogo esercizi', endpoint: 'esercizi', deletionPreview: true, deleteOnly: true, auditDetails: true,
    fields: [],
    columns: [{ key: 'nome', label: 'Nome' }, { key: 'gruppoMuscolare', label: 'Gruppo' },
      { key: 'descrizione', label: 'Descrizione' }],
  },
  'schede-admin': {
    title: 'Schede allenamento', endpoint: 'schede-allenamento', deletionPreview: true, deleteOnly: true, auditDetails: true,
    fields: [],
    columns: [{ key: 'titolo', label: 'Titolo' }, { key: 'utenteId', label: 'Cliente' },
      { key: 'istruttoreId', label: 'Istruttore' }, { key: 'dataCreazione', label: 'Creata', format: 'date' },
      { key: 'attiva', label: 'Attiva', format: 'boolean' }],
  },
  prescrizioni: {
    title: 'Esercizi della scheda', endpoint: 'allenamento-esercizi', prescriptions: true,
    fields: [ref('esercizioId', 'Esercizio', 'esercizi'), number('ordine', 'Ordine'), number('serie', 'Serie'),
      number('ripetizioni', 'Ripetizioni'), number('recuperoSecondi', 'Recupero (secondi)', 0),
      { key: 'note', label: 'Note', type: 'textarea', max: 2000 }],
    columns: [{ key: 'ordine', label: 'Ordine' }, { key: 'esercizioId', label: 'Esercizio', format: 'reference' },
      { key: 'serie', label: 'Serie' }, { key: 'ripetizioni', label: 'Ripetizioni' },
      { key: 'recuperoSecondi', label: 'Recupero (s)' }, { key: 'note', label: 'Note' }],
  },
};
