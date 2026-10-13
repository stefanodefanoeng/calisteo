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

Le impostazioni auth vanno fornite al processo backend tramite ambiente:

| Variabile | Uso |
| --- | --- |
| `CALISTEO_JWT_SECRET` | Chiave JWT casuale e sufficientemente lunga, mantenuta segreta |
| `CALISTEO_DB_PATH` | Percorso del nuovo database SQLite |
| `CALISTEO_BOOTSTRAP_ENABLED` | Abilitare esplicitamente la creazione del primo amministratore |
| `CALISTEO_ADMIN_EMAIL` | Email del primo amministratore |
| `CALISTEO_ADMIN_PASSWORD` | Password iniziale, non versionata |
| `CALISTEO_COOKIE_SECURE` | `true` in produzione; `false` soltanto per sviluppo HTTP locale |
| `CALISTEO_CORS_ORIGINS` | Origini esatte consentite, ad esempio `http://127.0.0.1:4200` in sviluppo |
| `CALISTEO_AUTH_RATE_LIMIT` | Tentativi per IP in 10 minuti, separatamente per login e registrazione; predefinito 20 |
| `CALISTEO_REFRESH_RATE_LIMIT` | Refresh per IP in 10 minuti; predefinito 300 |

Non inserire chiavi o credenziali reali nei sorgenti o nel repository.
In PowerShell, per generare una chiave casuale:

```powershell
$bytes = New-Object byte[] 48
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:CALISTEO_JWT_SECRET = [Convert]::ToBase64String($bytes)
$env:CALISTEO_DB_PATH = './data/calisteo-auth.db'
$env:CALISTEO_COOKIE_SECURE = 'false'
$env:CALISTEO_CORS_ORIGINS = 'http://127.0.0.1:4200'
$env:CALISTEO_BOOTSTRAP_ENABLED = 'true'
$env:CALISTEO_ADMIN_EMAIL = Read-Host 'Email amministratore'
$password = Read-Host 'Password iniziale amministratore' -AsSecureString
$env:CALISTEO_ADMIN_PASSWORD = [System.Net.NetworkCredential]::new('', $password).Password
.\mvnw.cmd spring-boot:run
```

La creazione iniziale e' idempotente e non deve sovrascrivere un account esistente.
Disabilitare il bootstrap dopo l'inizializzazione e rimuovere le variabili della
password dal processo di avvio. Non esiste una registrazione pubblica amministratore.
La password deve avere almeno 8 caratteri e non superare 72 byte UTF-8.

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
