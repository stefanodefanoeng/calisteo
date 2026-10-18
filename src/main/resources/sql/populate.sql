-- Dati dimostrativi per tutte le tabelle del progetto Calisteo (SQLite).
-- Eseguire dopo l'inizializzazione del NUOVO schema JPA, su tabelle VUOTE.
-- Include istruttori, una lezione disponibile e una scheda in bozza.
-- Lo script non cancella dati: se trova record esistenti, esegue ROLLBACK.
-- Il client SQL deve interrompere l'esecuzione al primo errore.
-- Il savepoint funziona anche se il client ha gia' aperto una transazione.
-- In quel caso il commit finale resta a carico del client.
-- PRAGMA foreign_keys non cambia impostazione dentro una transazione:
-- se il client la apre automaticamente, abilitare le FK prima nel client.
-- Se il controllo iniziale fallisce, ROLLBACK annulla anche la transazione
-- esterna: eseguire il seed senza altre modifiche pendenti nella sessione.
-- Non rieseguibile senza svuotare tutte le tabelle applicative.
-- Credenziali demo solo per lo sviluppo: tutti gli account usano
-- DemoCalisteo2026! (hash BCrypt pre-generato). Mai riutilizzare in produzione.
-- ID espliciti e inserimenti in ordine di dipendenza delle foreign key.
-- DATE/TIMESTAMP: millisecondi Unix compatibili con il driver SQLite JDBC.
-- TIME: millisecondi dal 1970-01-01, senza una data di calendario corrente.
-- Per TIME, 'utc' converte l'ora locale del 1970 nel valore letto da JDBC.
-- Eseguire con lo stesso fuso orario locale dell'applicazione.
-- Le date sono relative al giorno locale di esecuzione, fissato una sola volta.
-- Le associazioni molti-a-molti sono modellate tramite prenotazioni_lezione
-- e allenamento_esercizi; corso_giorni_settimana e' una ElementCollection.
PRAGMA foreign_keys = ON;
SAVEPOINT calisteo_populate;
-- Contesto temporaneo e protezione dei dati esistenti, anche se lo schema
-- generato da Hibernate non contiene vincoli FK fisici su SQLite.
-- Nessun trigger: compatibile con i client che separano le istruzioni con ';'.
CREATE TEMP TABLE _calisteo_seed (
    oggi TEXT NOT NULL,
    database_vuoto INTEGER NOT NULL,
    CONSTRAINT tabelle_applicative_devono_essere_vuote CHECK (database_vuoto = 1)
);
INSERT
    OR ROLLBACK INTO _calisteo_seed (oggi, database_vuoto)
SELECT date('now', 'localtime'),
    CASE
        WHEN EXISTS (
            SELECT 1
            FROM utenti
        )
        OR EXISTS (
            SELECT 1
            FROM tariffe_abbonamento
        )
        OR EXISTS (
            SELECT 1
            FROM esercizi
        )
        OR EXISTS (
            SELECT 1
            FROM corsi
        )
        OR EXISTS (
            SELECT 1
            FROM corso_giorni_settimana
        )
        OR EXISTS (
            SELECT 1
            FROM abbonamenti
        )
        OR EXISTS (
            SELECT 1
            FROM pagamenti
        )
        OR EXISTS (
            SELECT 1
            FROM lezioni
        )
        OR EXISTS (
            SELECT 1
            FROM prenotazioni_lezione
        )
        OR EXISTS (
            SELECT 1
            FROM schede_allenamento
        )
        OR EXISTS (
            SELECT 1
            FROM allenamento_esercizi
        )
        OR EXISTS (
            SELECT 1
            FROM auth_refresh_sessions
        ) THEN 0
        ELSE 1
    END;
-- 1. Utenti: un amministratore, tre clienti e due istruttori. Le registrazioni
-- precedono acquisti, pagamenti, prenotazioni e creazione delle schede.
WITH dati(
    id,
    nome,
    cognome,
    email,
    password,
    ruolo,
    giorni
) AS (
    VALUES (
            1,
            'Laura',
            'Bianchi',
            'laura.bianchi@example.com',
            '$2a$12$rOvnxrAYjJHcb/pGr.5fqOEpMWdtx.oXH3.66oE60tYtB3429zxNq',
            'AMMINISTRATORE',
            '-240 days'
        ),
        (
            2,
            'Marco',
            'Rossi',
            'marco.rossi@example.com',
            '$2a$12$rOvnxrAYjJHcb/pGr.5fqOEpMWdtx.oXH3.66oE60tYtB3429zxNq',
            'CLIENTE',
            '-210 days'
        ),
        (
            3,
            'Giulia',
            'Ferrari',
            'giulia.ferrari@example.com',
            '$2a$12$rOvnxrAYjJHcb/pGr.5fqOEpMWdtx.oXH3.66oE60tYtB3429zxNq',
            'CLIENTE',
            '-180 days'
        ),
        (
            4,
            'Luca',
            'Conti',
            'luca.conti@example.com',
            '$2a$12$rOvnxrAYjJHcb/pGr.5fqOEpMWdtx.oXH3.66oE60tYtB3429zxNq',
            'CLIENTE',
            '-150 days'
        ),
        (
            5,
            'Anna',
            'Verdi',
            'anna.verdi@example.com',
            '$2a$12$rOvnxrAYjJHcb/pGr.5fqOEpMWdtx.oXH3.66oE60tYtB3429zxNq',
            'ISTRUTTORE',
            '-240 days'
        ),
        (
            6,
            'Paolo',
            'Neri',
            'paolo.neri@example.com',
            '$2a$12$rOvnxrAYjJHcb/pGr.5fqOEpMWdtx.oXH3.66oE60tYtB3429zxNq',
            'ISTRUTTORE',
            '-240 days'
        )
)
INSERT INTO utenti (
        id,
        nome,
        cognome,
        email,
        password,
        ruolo,
        stato,
        data_registrazione,
        created_at,
        updated_at
    )
SELECT id,
    nome,
    cognome,
    email,
    password,
    ruolo,
    'ATTIVO',
    CAST(strftime('%s', date(oggi, giorni)) AS INTEGER) * 1000,
    CAST(
        strftime('%s', date(oggi, giorni) || ' 09:00:00') AS INTEGER
    ) * 1000,
    CAST(
        strftime('%s', date(oggi, giorni) || ' 09:00:00') AS INTEGER
    ) * 1000
FROM dati
    CROSS JOIN _calisteo_seed;
-- 2. Tariffe: tutte attive e acquistabili, con durata in mesi e prezzo EUR.
WITH dati(id, nome, descrizione, durata, prezzo) AS (
    VALUES (
            1,
            'Mensile Open',
            'Accesso alla sala attrezzi e ai corsi per un mese.',
            1,
            50.00
        ),
        (
            2,
            'Trimestrale Fitness',
            'Accesso completo per tre mesi, con scheda personalizzata.',
            3,
            135.00
        ),
        (
            3,
            'Annuale Premium',
            'Accesso completo per dodici mesi e revisione periodica della scheda.',
            12,
            480.00
        )
)
INSERT INTO tariffe_abbonamento (
        id,
        nome,
        descrizione,
        durata_mesi,
        prezzo,
        attiva,
        created_at,
        updated_at
    )
SELECT id,
    nome,
    descrizione,
    durata,
    prezzo,
    1,
    CAST(
        strftime('%s', date(oggi, '-240 days') || ' 08:00:00') AS INTEGER
    ) * 1000,
    CAST(
        strftime('%s', date(oggi, '-240 days') || ' 08:00:00') AS INTEGER
    ) * 1000
FROM dati
    CROSS JOIN _calisteo_seed;
-- 3. Catalogo esercizi: ciascun esercizio verra' utilizzato in almeno una scheda.
WITH dati(id, nome, descrizione, gruppo) AS (
    VALUES (
            1,
            'Squat con bilanciere',
            'Discesa controllata, schiena neutra e ginocchia in linea con i piedi.',
            'Quadricipiti e glutei'
        ),
        (
            2,
            'Panca piana con bilanciere',
            'Spinta orizzontale con scapole addotte e piedi stabili.',
            'Pettorali e tricipiti'
        ),
        (
            3,
            'Lat machine presa larga',
            'Trazione al petto senza oscillazioni del busto.',
            'Dorsali e bicipiti'
        ),
        (
            4,
            'Affondi con manubri',
            'Passo controllato e alternanza delle gambe; ripetizioni per lato.',
            'Quadricipiti e glutei'
        ),
        (
            5,
            'Shoulder press con manubri',
            'Spinta sopra la testa senza inarcare la zona lombare.',
            'Deltoidi e tricipiti'
        ),
        (
            6,
            'Crunch a terra',
            'Flessione controllata del busto senza tirare il collo.',
            'Addominali'
        )
)
INSERT INTO esercizi (
        id,
        nome,
        descrizione,
        gruppo_muscolare,
        created_at,
        updated_at
    )
SELECT id,
    nome,
    descrizione,
    gruppo,
    CAST(
        strftime('%s', date(oggi, '-240 days') || ' 08:30:00') AS INTEGER
    ) * 1000,
    CAST(
        strftime('%s', date(oggi, '-240 days') || ' 08:30:00') AS INTEGER
    ) * 1000
FROM dati
    CROSS JOIN _calisteo_seed;
-- 4. Corsi e giorni settimanali: le lezioni di esempio rispettano questi calendari.
WITH dati(id, nome, descrizione, capienza, inizio, fine) AS (
    VALUES (
            1,
            'Yoga e mobilita',
            'Respirazione, equilibrio e mobilita articolare.',
            15,
            '18:00:00',
            '19:00:00'
        ),
        (
            2,
            'Functional training',
            'Circuito a corpo libero e piccoli attrezzi, intensita progressiva.',
            12,
            '19:00:00',
            '20:00:00'
        ),
        (
            3,
            'Pilates base',
            'Controllo posturale e rinforzo del core per principianti.',
            10,
            '17:00:00',
            '18:00:00'
        )
)
INSERT INTO corsi (
        id,
        istruttore_id,
        nome,
        descrizione,
        max_partecipanti,
        data_inizio,
        data_fine,
        ora_inizio,
        ora_fine,
        attivo,
        created_at,
        updated_at
    )
SELECT id,
    CASE WHEN id = 2 THEN 6 ELSE 5 END,
    nome,
    descrizione,
    capienza,
    CAST(
        strftime('%s', date(oggi, '-60 days')) AS INTEGER
    ) * 1000,
    CAST(
        strftime('%s', date(oggi, '+120 days')) AS INTEGER
    ) * 1000,
    CAST(
        strftime('%s', '1970-01-01 ' || inizio, 'utc') AS INTEGER
    ) * 1000,
    CAST(
        strftime('%s', '1970-01-01 ' || fine, 'utc') AS INTEGER
    ) * 1000,
    1,
    CAST(
        strftime('%s', date(oggi, '-65 days') || ' 09:00:00') AS INTEGER
    ) * 1000,
    CAST(
        strftime('%s', date(oggi, '-65 days') || ' 09:00:00') AS INTEGER
    ) * 1000
FROM dati
    CROSS JOIN _calisteo_seed;
INSERT INTO corso_giorni_settimana (corso_id, giorno_settimana)
VALUES (1, 'LUNEDI'),
    (1, 'MERCOLEDI'),
    (2, 'MARTEDI'),
    (2, 'GIOVEDI'),
    (3, 'VENERDI'),
    (3, 'SABATO');
-- 5. Abbonamenti: uno storico scaduto di Marco e uno attivo per cliente.
-- La scadenza e' inizio + durata_mesi - 1 giorno, limitando il giorno
-- all'ultimo disponibile del mese (come LocalDate.plusMonths).
-- Non usa 'floor', non disponibile nelle versioni SQLite meno recenti.
-- Marco: tariffa 1; Giulia: tariffa 2; Luca: tariffa 3.
-- Gli importi vengono inizializzati e poi ricalcolati dai pagamenti reali del seed.
WITH dati(id, utente, tariffa, stato, decorrenza) AS (
    VALUES (1, 2, 1, 'SCADUTO', '-3 months'),
        (2, 2, 1, 'ATTIVO', '-14 days'),
        (3, 3, 2, 'ATTIVO', '-1 month'),
        (4, 4, 3, 'ATTIVO', '-2 months')
),
inizi AS (
    SELECT d.*,
        t.prezzo,
        t.durata_mesi,
        CASE
            WHEN instr(decorrenza, 'days') > 0 THEN date(oggi, decorrenza)
            ELSE date(
                oggi,
                'start of month',
                decorrenza,
                '+' || (
                    MIN(
                        CAST(strftime('%d', oggi) AS INTEGER),
                        CAST(
                            strftime(
                                '%d',
                                date(
                                    oggi,
                                    'start of month',
                                    decorrenza,
                                    '+1 month',
                                    '-1 day'
                                )
                            ) AS INTEGER
                        )
                    ) - 1
                ) || ' days'
            )
        END AS inizio
    FROM dati d
        JOIN tariffe_abbonamento t ON t.id = d.tariffa
        CROSS JOIN _calisteo_seed
),
periodi AS (
    SELECT inizi.*,
        date(
            inizio,
            'start of month',
            '+' || durata_mesi || ' months',
            '+' || (
                MIN(
                    CAST(strftime('%d', inizio) AS INTEGER),
                    CAST(
                        strftime(
                            '%d',
                            date(
                                inizio,
                                'start of month',
                                '+' || durata_mesi || ' months',
                                '+1 month',
                                '-1 day'
                            )
                        ) AS INTEGER
                    )
                ) - 1
            ) || ' days',
            '-1 day'
        ) AS fine
    FROM inizi
)
INSERT INTO abbonamenti (
        id,
        utente_id,
        tariffa_abbonamento_id,
        data_inizio,
        data_fine,
        stato,
        importo_totale_pagato,
        importo_residuo,
        created_at,
        updated_at
    )
SELECT id,
    utente,
    tariffa,
    CAST(
        strftime('%s', inizio) AS INTEGER
    ) * 1000,
    CAST(strftime('%s', fine) AS INTEGER) * 1000,
    stato,
    0.00,
    prezzo,
    CAST(
        strftime('%s', inizio || ' 09:00:00') AS INTEGER
    ) * 1000,
    CAST(
        strftime('%s', inizio || ' 09:00:00') AS INTEGER
    ) * 1000
FROM periodi;
-- 6. Pagamenti: saldo unico per Marco e Luca, acconto e saldo per Giulia.
-- La tariffa e il prezzo snapshot sono ricavati dall'abbonamento associato.
WITH dati(id, abbonamento, importo, giorni, metodo, note) AS (
    VALUES (
            1,
            1,
            50.00,
            0,
            'CONTANTI',
            'Saldo del precedente abbonamento mensile.'
        ),
        (
            2,
            2,
            50.00,
            0,
            'BANCOMAT',
            'Saldo del rinnovo mensile.'
        ),
        (
            3,
            3,
            70.00,
            0,
            'CARTA',
            'Acconto del trimestrale.'
        ),
        (
            4,
            3,
            65.00,
            7,
            'SATISPAY',
            'Saldo del trimestrale dopo una settimana.'
        ),
        (
            5,
            4,
            480.00,
            0,
            'BONIFICO',
            'Saldo annuale con bonifico confermato.'
        )
)
INSERT INTO pagamenti (
        id,
        abbonamento_id,
        tariffa_abbonamento_id,
        importo,
        prezzo_tariffa,
        data_pagamento,
        ora_pagamento,
        metodo_pagamento,
        note,
        created_at,
        updated_at
    )
SELECT d.id,
    a.id,
    a.tariffa_abbonamento_id,
    d.importo,
    t.prezzo,
    a.data_inizio + giorni * 86400000,
    CAST(
        strftime('%s', '1970-01-01 10:00:00', 'utc') AS INTEGER
    ) * 1000,
    metodo,
    note,
    a.data_inizio + giorni * 86400000 + 36000000,
    a.data_inizio + giorni * 86400000 + 36000000
FROM dati d
    JOIN abbonamenti a ON a.id = d.abbonamento
    JOIN tariffe_abbonamento t ON t.id = a.tariffa_abbonamento_id;
-- L'inserimento SQL non attiva i servizi Java: aggiorniamo esplicitamente
-- i totali come PagamentoServiceImpl (residuo = prezzo - somma versamenti).
UPDATE abbonamenti
SET importo_totale_pagato = (
        SELECT SUM(p.importo)
        FROM pagamenti p
        WHERE p.abbonamento_id = abbonamenti.id
    ),
    importo_residuo = (
        SELECT t.prezzo
        FROM tariffe_abbonamento t
        WHERE t.id = abbonamenti.tariffa_abbonamento_id
    ) - (
        SELECT SUM(p.importo)
        FROM pagamenti p
        WHERE p.abbonamento_id = abbonamenti.id
    ),
    updated_at = MAX(
        created_at,
        (
            SELECT MAX(p.created_at)
            FROM pagamenti p
            WHERE p.abbonamento_id = abbonamenti.id
        )
    );
-- 7. Lezioni: un appuntamento passato e uno futuro per ogni corso.
-- La lezione 2 e' disponibile dopo rinuncia, con prenotazioni conservate.
-- 'weekday N' usa 0=domenica, 1=lunedi, ..., 6=sabato.
-- Passate: tra 8 e 2 giorni fa; future: tra 1 e 7 giorni da oggi.
WITH dati(id, corso, distanza, giorno) AS (
    VALUES (1, 1, '-8 days', 'weekday 1'),
        (2, 1, '+1 day', 'weekday 1'),
        (3, 2, '-8 days', 'weekday 2'),
        (4, 2, '+1 day', 'weekday 2'),
        (5, 3, '-8 days', 'weekday 5'),
        (6, 3, '+1 day', 'weekday 5')
)
INSERT INTO lezioni (
        id,
        corso_id,
        istruttore_id,
        versione,
        data_lezione,
        ora_inizio,
        ora_fine,
        max_partecipanti,
        annullata,
        created_at,
        updated_at
    )
SELECT d.id,
    c.id,
    CASE WHEN d.id = 2 THEN NULL ELSE c.istruttore_id END,
    0,
    CAST(
        strftime('%s', date(oggi, distanza, giorno)) AS INTEGER
    ) * 1000,
    c.ora_inizio,
    c.ora_fine,
    c.max_partecipanti,
    0,
    CAST(
        strftime('%s', date(oggi, '-21 days') || ' 09:00:00') AS INTEGER
    ) * 1000,
    CAST(
        strftime('%s', date(oggi, '-21 days') || ' 09:00:00') AS INTEGER
    ) * 1000
FROM dati d
    JOIN corsi c ON c.id = d.corso
    CROSS JOIN _calisteo_seed;
-- 8. Prenotazioni: ogni cliente frequenta piu' corsi e ogni lezione ha due
-- clienti distinti. PRESENTE/ASSENTE solo nel passato; PRENOTATA/CANCELLATA
-- nel futuro. Tutti dispongono di un abbonamento valido alla data della lezione.
-- Le prenotazioni passate precedono la lezione di tre giorni; quelle future
-- sono state inserite ieri. Solo PRENOTATA/PRESENTE occupano un posto.
WITH dati(id, utente, lezione, stato) AS (
    VALUES (1, 2, 1, 'PRESENTE'),
        (2, 3, 1, 'PRESENTE'),
        (3, 2, 2, 'PRENOTATA'),
        (4, 3, 2, 'PRENOTATA'),
        (5, 2, 3, 'PRESENTE'),
        (6, 4, 3, 'ASSENTE'),
        (7, 2, 4, 'PRENOTATA'),
        (8, 4, 4, 'PRENOTATA'),
        (9, 3, 5, 'PRESENTE'),
        (10, 4, 5, 'PRESENTE'),
        (11, 3, 6, 'PRENOTATA'),
        (12, 4, 6, 'CANCELLATA')
),
prenotazioni AS (
    SELECT d.*,
        l.data_lezione,
        l.ora_fine,
        CASE
            WHEN stato IN ('PRESENTE', 'ASSENTE') THEN l.data_lezione - 3 * 86400000 + 43200000
            ELSE CAST(
                strftime('%s', date(oggi, '-1 day') || ' 12:00:00') AS INTEGER
            ) * 1000
        END AS istante
    FROM dati d
        JOIN lezioni l ON l.id = d.lezione
        CROSS JOIN _calisteo_seed
)
INSERT INTO prenotazioni_lezione (
        id,
        utente_id,
        lezione_id,
        stato,
        data_prenotazione,
        created_at,
        updated_at
    )
SELECT id,
    utente,
    lezione,
    stato,
    istante,
    istante,
    CASE
        WHEN stato IN ('PRESENTE', 'ASSENTE') THEN data_lezione + ora_fine
        WHEN stato = 'CANCELLATA' THEN istante + 3600000
        ELSE istante
    END
FROM prenotazioni;
-- 9. Schede: una sola scheda attiva per cliente e una bozza senza destinatario.
WITH dati(id, utente, titolo, descrizione) AS (
    VALUES (
            1,
            2,
            'Forza di base - Marco',
            'Tre sedute settimanali; progressione graduale dei carichi.'
        ),
        (
            2,
            3,
            'Tonificazione - Giulia',
            'Due sedute settimanali alternate a yoga e Pilates.'
        ),
        (
            3,
            4,
            'Condizionamento generale - Luca',
            'Due sedute settimanali, abbinate al functional training.'
        ),
        (
            4,
            NULL,
            'Bozza forza',
            'Scheda da completare e assegnare a un cliente.'
        )
)
INSERT INTO schede_allenamento (
        id,
        utente_id,
        istruttore_id,
        titolo,
        descrizione,
        data_creazione,
        attiva,
        created_at,
        updated_at
    )
SELECT id,
    utente,
    CASE WHEN id = 3 THEN 6 ELSE 5 END,
    titolo,
    descrizione,
    CAST(
        strftime('%s', date(oggi, '-21 days')) AS INTEGER
    ) * 1000,
    CASE WHEN utente IS NULL THEN 0 ELSE 1 END,
    CAST(
        strftime('%s', date(oggi, '-21 days') || ' 10:00:00') AS INTEGER
    ) * 1000,
    CAST(
        strftime('%s', date(oggi, '-21 days') || ' 10:00:00') AS INTEGER
    ) * 1000
FROM dati
    CROSS JOIN _calisteo_seed;
-- 10. Esercizi: tre per scheda assegnata; la bozza non ha ancora esercizi.
-- Gli stessi esercizi possono essere riutilizzati in schede diverse.
WITH dati(
    id,
    scheda,
    esercizio,
    ordine,
    serie,
    ripetizioni,
    recupero,
    note
) AS (
    VALUES (
            1,
            1,
            1,
            1,
            4,
            8,
            120,
            'Riscaldamento prima delle serie allenanti.'
        ),
        (
            2,
            1,
            2,
            2,
            4,
            8,
            120,
            'Scegliere un carico che consenta due ripetizioni di margine.'
        ),
        (
            3,
            1,
            3,
            3,
            3,
            10,
            90,
            'Controllare la fase eccentrica.'
        ),
        (
            4,
            2,
            4,
            1,
            3,
            12,
            60,
            'Dodici ripetizioni per ciascuna gamba.'
        ),
        (
            5,
            2,
            5,
            2,
            3,
            12,
            60,
            'Utilizzare manubri leggeri e mantenere il busto stabile.'
        ),
        (
            6,
            2,
            6,
            3,
            3,
            15,
            45,
            'Espirare durante la flessione del busto.'
        ),
        (
            7,
            3,
            1,
            1,
            3,
            10,
            90,
            'Carico moderato e movimento controllato.'
        ),
        (
            8,
            3,
            3,
            2,
            3,
            12,
            75,
            'Evitare compensi con il busto.'
        ),
        (
            9,
            3,
            6,
            3,
            3,
            20,
            45,
            'Interrompere la serie se si perde il controllo posturale.'
        )
)
INSERT INTO allenamento_esercizi (
        id,
        scheda_allenamento_id,
        esercizio_id,
        ordine,
        serie,
        ripetizioni,
        recupero_secondi,
        note,
        created_at,
        updated_at
    )
SELECT id,
    scheda,
    esercizio,
    ordine,
    serie,
    ripetizioni,
    recupero,
    note,
    CAST(
        strftime('%s', date(oggi, '-21 days') || ' 10:30:00') AS INTEGER
    ) * 1000,
    CAST(
        strftime('%s', date(oggi, '-21 days') || ' 10:30:00') AS INTEGER
    ) * 1000
FROM dati
    CROSS JOIN _calisteo_seed;
DROP TABLE _calisteo_seed;
-- Lasciare RELEASE come ultima istruzione, senza commenti successivi:
-- SQLTools SQLite tenta di eseguire un commento finale come query autonoma.
-- Totali: 4 utenti, 3 tariffe, 6 esercizi, 3 corsi, 6 giorni dei corsi,
-- 4 abbonamenti, 5 pagamenti, 6 lezioni, 12 prenotazioni,
-- 3 schede e 9 associazioni allenamento-esercizio.
RELEASE SAVEPOINT calisteo_populate;