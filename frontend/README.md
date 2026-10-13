# Frontend Calisteo

Angular 22.2 e Angular Material, con componenti standalone e TypeScript strict.
Consultare la [guida del progetto](../README.md) per backend, autenticazione,
bootstrap amministratore e configurazione del database separato.

Usare Node 24 LTS compatibile (`>=24.15.0` nella linea 24).

```powershell
npm ci
npm start
npm test
npm run build
```

Il server dev e' `http://127.0.0.1:4200`, con proxy `/api` verso
`http://127.0.0.1:8080`. La build pubblicabile e' in `dist/frontend/browser`.
Nessuna chiave JWT o credenziale amministrativa va nel frontend.

## Test end-to-end

Avviare backend e frontend su un **database di test nuovo** con bootstrap
amministratore. Non eseguire questo test sul database reale: crea account,
tariffe, abbonamenti, pagamenti, corsi, lezioni, schede e prenotazioni.

Fornire `CALISTEO_E2E_ADMIN_EMAIL` e `CALISTEO_E2E_ADMIN_PASSWORD`
tramite ambiente; facoltativamente `CALISTEO_E2E_URL` per un URL locale
diverso da quello predefinito.

```powershell
npx playwright install chromium
npm run test:e2e
```

Il test copre tutti i pannelli, accesso negato, ripristino sessione, subentro
senza perdita di prenotazioni, prenotazione/cancellazione e layout mobile.
Non registra trace che potrebbero contenere dati di autenticazione.

Login e registrazione sono limitati per IP. Per molte esecuzioni consecutive,
attendere la finestra di 10 minuti oppure configurare un limite maggiore
tramite `CALISTEO_AUTH_RATE_LIMIT` **soltanto nel backend del database di test**.
