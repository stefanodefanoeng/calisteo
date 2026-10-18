-- ATTENZIONE: elimina TUTTI i dati dalle 12 tabelle applicative di Calisteo,
-- inclusi i dati demo e quelli inseriti manualmente o tramite API.
-- Non elimina tabelle, indici o vincoli e non modifica lo schema.
-- Eseguire sul database SQLite gia' inizializzato dall'applicazione.
-- Ordine figli -> genitori, valido anche con foreign key fisiche attive.
-- Idempotente: rieseguibile anche quando tutte le tabelle sono vuote.
-- Il client SQL deve interrompere l'esecuzione al primo errore.
-- In caso di errore, annullare con ROLLBACK TO SAVEPOINT calisteo_cleanup
-- e chiudere il savepoint con RELEASE SAVEPOINT calisteo_cleanup.
-- SAVEPOINT funziona anche dentro una transazione aperta dal client;
-- in quel caso il commit finale resta a carico del client.
-- PRAGMA foreign_keys non cambia impostazione dentro una transazione:
-- abilitare le FK nel client prima di aprire la transazione esterna.
-- Eseguire senza scritture concorrenti dell'applicazione.
PRAGMA foreign_keys = ON;
SAVEPOINT calisteo_cleanup;
-- Figli e associazioni: nessun filtro su ID o provenienza dei dati.
-- Elimina i pagamenti completi, compresi data_pagamento e ora_pagamento.
DELETE FROM pagamenti;
DELETE FROM allenamento_esercizi;
DELETE FROM prenotazioni_lezione;
DELETE FROM auth_refresh_sessions;
-- Entita' che dipendono dagli utenti, dalle tariffe o dai corsi.
DELETE FROM abbonamenti;
DELETE FROM schede_allenamento;
DELETE FROM lezioni;
DELETE FROM corso_giorni_settimana;
-- I corsi referenziano gli istruttori: eliminarli prima degli utenti.
DELETE FROM corsi;
DELETE FROM utenti;
DELETE FROM tariffe_abbonamento;
DELETE FROM esercizi;
RELEASE SAVEPOINT calisteo_cleanup;