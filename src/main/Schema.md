 ## Schema attuale delle relazioni

**Legenda:** `1 → N` = uno a molti. Il riferimento dal figlio al padre è obbligatorio, salvo dove indicato.

| Entity | Relazioni |
|---|---|
| `Utente` | Account con ruolo **CLIENTE**, **ISTRUTTORE** o **AMMINISTRATORE**. Come cliente: `1 → N` abbonamenti, prenotazioni e schede. Come istruttore: `1 → N` corsi, lezioni e schede. |
| `TariffaAbbonamento` | `1 → N` abbonamenti e pagamenti. |
| `Abbonamento` | Appartiene a **un cliente** e **una tariffa**. Ha `1 → N` pagamenti. |
| `Pagamento` | Riferisce **un abbonamento** e **una tariffa**; conserva anche il prezzo della tariffa applicato al pagamento e registra separatamente data e ora del versamento. |
| `Corso` | Appartiene a un istruttore, facoltativo dopo la cancellazione del titolare. Ha `1 → N` lezioni e una collezione di giorni settimanali in una tabella dedicata. |
| `Lezione` | Appartiene a **un corso**. Ha **un istruttore facoltativo**, indipendente da quello del corso dopo un subentro. Ha `1 → N` prenotazioni. |
| `PrenotazioneLezione` | Collega **un cliente** a **una lezione**. |
| `SchedaAllenamento` | Appartiene a un istruttore, facoltativo dopo la cancellazione dell'autore, e facoltativamente a un cliente: senza cliente è una bozza. Ha `1 → N` righe di esercizi. |
| `AllenamentoEsercizio` | Collega **una scheda** a **un esercizio**, aggiungendo ordine, serie, ripetizioni, recupero e note. |
| `Esercizio` | Elemento del catalogo condiviso. Può essere utilizzato in `N` righe di schede diverse. |
| `AuthRefreshSession` | Sessione di autenticazione associata a **un utente tramite ID**, senza relazione JPA. Un utente può avere più sessioni. |

Per `Pagamento`, `data_pagamento` contiene solo la data e `ora_pagamento` contiene l'ora; entrambi sono obbligatori e sono esposti dall'API come `dataPagamento` e `oraPagamento`.

### Vista compatta delle dipendenze

```text
Utente (CLIENTE)
 ├─ Abbonamenti ── Pagamenti
 ├─ Prenotazioni ──→ Lezioni
 └─ Schede ── AllenamentoEsercizio ──→ Esercizi

Utente (ISTRUTTORE)
 ├─ Corsi
 │   ├─ Giorni della settimana
 │   └─ Lezioni ── Prenotazioni
 ├─ Lezioni assegnate (anche di corsi altrui)
 └─ Schede ── AllenamentoEsercizio

TariffaAbbonamento
 ├─ Abbonamenti
 └─ Pagamenti

Utente (qualsiasi ruolo)
 └─ Sessioni di autenticazione
```

**Attenzione:** cancellare una prenotazione non implica cancellare la lezione; cancellare una riga della scheda non implica cancellare l’esercizio dal catalogo. Sono riferimenti condivisi, non figli da eliminare automaticamente.

## Regole di cancellazione fisica

| Oggetto | Comportamento attuale |
|---|---|
| Utente CLIENTE | Solo un amministratore. Elimina fisicamente abbonamenti, pagamenti, prenotazioni, schede e relative righe di esercizio, quindi sessioni di autenticazione e utente. |
| Utente ISTRUTTORE | Solo un amministratore. Conserva corsi, lezioni, prenotazioni e schede; scollega l'istruttore da corsi/schede e dalle lezioni a lui assegnate. Le altre assegnazioni restano invariate. |
| Utente AMMINISTRATORE | Solo un amministratore. Non può eliminare il proprio account né l'ultimo account amministratore. |
| Tariffa | Solo un amministratore. Elimina abbonamenti e pagamenti che la referenziano. |
| Abbonamento | Solo un amministratore. Elimina i relativi pagamenti e l'abbonamento, così il cliente può ricevere un nuovo abbonamento. |
| Prenotazione | Solo un amministratore o l'istruttore della lezione. Eliminazione fisica protetta da lock; i posti disponibili sono derivati dalle prenotazioni attive. |
| Scheda | Solo un amministratore o il suo istruttore. La conferma mostra il cliente; vengono eliminate prima le righe `AllenamentoEsercizio`. |
| Esercizio | Solo un amministratore o un istruttore. La conferma mostra quante schede lo usano; si eliminano le sole righe che referenziano l'esercizio. |
| Riga della scheda | Eliminazione fisica; non elimina né la scheda né l'esercizio condiviso. |

Le anteprime di eliminazione vengono ricalcolate sul server prima dell'operazione; cancellazioni e rimozioni dei figli sono transazionali. La UI richiede conferma anche quando i conteggi sono tutti zero.

## Gestione degli elementi orfani

Dopo la cancellazione di un istruttore, corsi e schede senza titolare e lezioni senza assegnatario sono elencati in **Da assegnare** per amministratori e istruttori. Un istruttore può prendere in carico a proprio nome; un amministratore sceglie l'istruttore destinatario. La presa in carico non cancella né modifica le prenotazioni. Una lezione senza istruttore non accetta nuove prenotazioni.

Per rendere ammissibili questi stati, `corsi.istruttore_id` e `schede_allenamento.istruttore_id` sono nullable nello schema creato dall'applicazione. I database vengono inizializzati vuoti, quindi non è necessaria una migrazione di database preesistenti.

## Audit

Le dieci entity di dominio che estendono `BaseEntity` hanno i campi comuni, in quest'ordine: `createdAt`, `createdBy`, `updatedAt`, `updatedBy` (oltre all'ID). Nel database le colonne si chiamano `created_at`, `created_by`, `updated_at` e `updated_by`.

I timestamp vengono aggiornati tramite auditing JPA. `createdBy` e `updatedBy` contengono l'ID dell'utente autenticato che ha creato o modificato il record. Sono nullable: registrazione pubblica e bootstrap iniziale non hanno un attore autenticato; se un utente viene eliminato, i suoi ID vengono azzerati nei campi audit di tutte le entity di dominio. Non sono relazioni funzionali e non sono conservati come riferimenti storici.

Le sessioni di autenticazione e la tabella tecnica dei giorni settimanali non estendono `BaseEntity` e non hanno questi campi.

## Campi predisposti per l'archiviazione

Le dieci entity di dominio ereditano anche `archived`, `archivedAt`, `archivedBy` e `archiveReason`, mappati nelle colonne `archived`, `archived_at`, `archived_by` e `archive_reason`.

`archived` non ammette null e ha valore iniziale e default SQL `false`. Gli altri campi sono nullable: timestamp dell'archiviazione, ID dell'autore (senza relazione JPA) e motivo, lungo al massimo 2000 caratteri nello schema JPA.

Questi campi sono solo predisposti: non vengono valorizzati automaticamente e non modificano ancora cancellazioni, filtri, autorizzazioni o API. Le logiche di archiviazione e ripristino saranno definite separatamente.