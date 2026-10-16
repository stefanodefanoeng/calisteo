# Calisteo

Applicazione palestra con backend Spring Boot/SQLite e frontend Angular Material.
Interfaccia italiana responsive, con area pubblica e pannelli CLIENTE, ISTRUTTORE
e AMMINISTRATORE. Le autorizzazioni sono verificate dal backend, non solo dalle
rotte Angular.

## Requisiti

- Java 25 o successivo compatibile con il progetto; Maven Wrapper incluso.
- Angular 22.2 richiede Node `^22.22.3`, `^24.15.0` oppure `>=26.0.0`.
  Si consiglia Node 24 LTS, indicato anche in `frontend/.nvmrc`.
  Node 25 non rientra nelle versioni supportate da Angular.
- npm e un browser moderno.

## Configurazione e primo avvio

Usare un **nuovo database**, non il database precedente con password in chiaro.
Il percorso di sviluppo autenticato predefinito e' `data/calisteo-auth.db`;
il precedente `data/calisteo.db` non viene migrato, cancellato o popolato.

Per il primo avvio locale, modifica `src/main/resources/application.properties`
prima di avviare il backend. Imposta queste proprieta':

| Proprieta' | Valore per lo sviluppo locale |
| --- | --- |
| `spring.datasource.url` | `jdbc:sqlite:./data/calisteo-auth.db` (database nuovo) |
| `calisteo.auth.jwt-secret` | Una chiave casuale di almeno 32 byte; generala con un password manager e non riutilizzarla |
| `calisteo.auth.cookie-secure` | `false` (solo per HTTP locale) |
| `calisteo.auth.bootstrap-enabled` | `true` al primo avvio per creare l'amministratore |
| `calisteo.auth.admin-email` | L'email scelta per l'amministratore |
| `calisteo.auth.admin-password` | Una password iniziale di almeno 8 caratteri |
| `calisteo.cors.allowed-origins` | `http://127.0.0.1:4200` |

Lascia i limiti di autenticazione ai valori predefiniti. Inserisci i valori senza
virgolette. Non salvare o versionare chiavi e password reali nel repository:
`application.properties` e' un file versionato, quindi non committare le modifiche
locali contenenti credenziali.

Avvia il backend dalla cartella principale:

```powershell
.\mvnw.cmd spring-boot:run
```

La creazione iniziale e' idempotente e non sovrascrive un account esistente.
Dopo che il primo avvio ha creato l'amministratore, ferma il backend e imposta
`calisteo.auth.bootstrap-enabled=false`; svuota anche `calisteo.auth.admin-email`
e `calisteo.auth.admin-password`. Non esiste una registrazione pubblica
amministratore. La password deve avere almeno 8 caratteri e non superare 72 byte
UTF-8.

In un altro terminale:

```powershell
Set-Location .\frontend
npm ci
npm start
```

Aprire `http://127.0.0.1:4200`. Le chiamate `/api` sono inoltrate dal proxy Angular
a `http://127.0.0.1:8080`; usare lo stesso hostname nel browser e nel proxy.
Non serve abilitare CORS indiscriminatamente.

## Aree e flussi

- **Visitatore:** catalogo corsi attivi, login, registrazione esclusivamente CLIENTE.
  Registrarsi non attiva un abbonamento.
- **Amministratore:** clienti, istruttori, tariffe, abbonamenti, pagamenti e reset
  delle password cliente/istruttore. Non gestisce corsi, lezioni o schede.
- **Istruttore:** propri corsi e lezioni, rinuncia senza perdere prenotazioni,
  subentro nelle lezioni disponibili, schede proprie e catalogo esercizi condiviso.
  Le schede senza cliente sono bozze non attive. Una sola scheda attiva per cliente.
- **Cliente:** calendario e prenotazioni personali, cancellazione prima
  dell'inizio, propri abbonamenti, scheda assegnata, profilo e cambio password.
  Prenotare richiede abbonamento ATTIVO valido alla data della lezione, cliente
  non sospeso, lezione futura non annullata con istruttore e posti disponibili.

I pagamenti sono **registrazioni amministrative**: non sono transazioni online.
Segnare un abbonamento scaduto conserva lo storico. Cancellare una prenotazione
la marca CANCELLATA, senza eliminare la storia. I totali economici sono calcolati
dal backend, non digitati manualmente nel frontend.

Gli elenchi sono limitati dal server alle risorse autorizzate; ricerca e
paginazione dell'interfaccia operano su questi risultati nel browser.
La paginazione server non e' implementata in questa versione.

## Autenticazione

- JWT di accesso tenuto soltanto in memoria, mai nel localStorage/sessionStorage.
- Refresh token in cookie HttpOnly, con rotazione e revoca; Angular ripristina
  l'accesso dopo reload senza salvare il token accessibile a JavaScript.
- Le operazioni auth con cookie sono protette da CSRF. L'access token viene
  aggiunto soltanto a URL relativi `/api`, mai a chiamate verso terze parti.
  Tutte le scritture `/api/auth/*` richiedono `X-XSRF-TOKEN`, anche con Bearer;
  le altre API autenticate tramite Bearer non richiedono questo header.
- Ruolo, account e validita' della sessione vengono verificati dal server.
  Logout, cambio/reset password e revoca account invalidano gli accessi pertinenti.
- Il reset amministrativo non invia email: la nuova password va consegnata
  tramite un canale appropriato fuori dall'applicazione.
- Nessun SMTP, login social, utente multiruolo, gateway di pagamento o app mobile.
  Il protocollo Bearer consente futuri client esterni, non inclusi in questa versione.

I vecchi CRUD non sono piu' pubblici. Per creazioni personali, prenotazione e
subentro l'identita' e' ricavata dall'accesso autenticato, non da un ID dichiarato.

## Verifiche

```powershell
.\mvnw.cmd test
Set-Location .\frontend
npm test
npm run build
```

Per i test browser completi vedere [frontend/README.md](frontend/README.md).
Richiedono un backend avviato su un database separato con credenziali
amministratore fornite tramite ambiente.

I test backend devono usare database dedicati. Gli script SQL di seed e pulizia
vanno eseguiti soltanto su database dimostrativi esplicitamente scelti:
`cleanup.sql` elimina dati e **non** deve essere eseguito sul database reale.

## Produzione

Servire `frontend/dist/frontend/browser` con HTTPS e un reverse proxy sullo
stesso origin delle API. Configurare:

- `/api/` verso Spring Boot, senza fallback alla SPA;
- rotte Angular verso `index.html` se il file statico non esiste;
- cookie refresh `Secure`, configurazione CSRF e origini CORS esplicite;
- chiave JWT esterna, bootstrap disabilitato e database persistente protetto;
- Swagger/OpenAPI non pubblici in produzione.

Esempio di instradamento Nginx, da integrare nella propria configurazione HTTPS:

```nginx
location /api/ {
    proxy_pass http://127.0.0.1:8080;
    proxy_set_header Host $host;
    proxy_set_header X-Forwarded-Proto $scheme;
}
location / {
    try_files $uri $uri/ /index.html;
}
```

Non usare una chiave di test, credenziali demo, HTTP o origini wildcard in produzione.
