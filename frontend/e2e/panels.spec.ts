import { randomUUID } from 'node:crypto';
import { expect, test, APIRequestContext, Page } from '@playwright/test';

interface Login { accessToken: string; utente: { id: number; ruolo: string }; }
const adminEmail = process.env['CALISTEO_E2E_ADMIN_EMAIL'];
const adminPassword = process.env['CALISTEO_E2E_ADMIN_PASSWORD'];

async function csrf(request: APIRequestContext): Promise<string> {
  const response = await request.get('/api/auth/csrf');
  expect(response.ok()).toBe(true);
  const state = await request.storageState();
  const cookie = state.cookies.find(c => c.name === 'XSRF-TOKEN');
  expect(cookie).toBeDefined();
  return decodeURIComponent(cookie!.value);
}
async function login(request: APIRequestContext, email: string, password: string): Promise<Login> {
  const token = await csrf(request);
  const response = await request.post('/api/auth/login', {
    data: { email, password }, headers: { 'X-XSRF-TOKEN': token },
  });
  expect(response.ok()).toBe(true);
  return response.json();
}
function futureDate(days: number): string {
  const date = new Date(); date.setDate(date.getDate() + days);
  return `${date.getFullYear()}-${String(date.getMonth()+1).padStart(2,'0')}-${String(date.getDate()).padStart(2,'0')}`;
}
async function select(page: Page, label: string, option: string): Promise<void> {
  await page.getByRole('combobox', { name: label, exact: true }).click();
  await page.getByRole('option', { name: option, exact: true }).click();
}

test('quattro accessi, autorizzazioni e percorso amministratore -> istruttore -> cliente', async ({ browser, page, request }) => {
  if (!adminEmail || !adminPassword) throw new Error('Definire CALISTEO_E2E_ADMIN_EMAIL e CALISTEO_E2E_ADMIN_PASSWORD per il database dedicato.');
  const suffix = randomUUID().slice(0, 8);
  const clientEmail = `cliente-${suffix}@example.com`;
  const instructorEmail = `istruttore-${suffix}@example.com`;
  const password = `Test-${randomUUID()}`;
  await page.goto('/');
  await expect(page.getByRole('heading', { name: /Trova il tuo ritmo/ })).toBeVisible();
  await page.goto('/registrazione');
  await page.getByLabel('Nome', { exact: true }).fill('Cliente');
  await page.getByLabel('Cognome', { exact: true }).fill(suffix);
  await page.getByLabel('Email', { exact: true }).fill(clientEmail);
  await page.getByLabel('Password', { exact: true }).fill(password);
  await page.getByLabel('Conferma password', { exact: true }).fill(password);
  const registrationResponse = page.waitForResponse(r => r.url().endsWith('/api/auth/register') && r.request().method() === 'POST');
  await page.getByRole('button', { name: 'Registrati', exact: true }).click();
  const clientLogin: Login = await (await registrationResponse).json();
  await expect(page).toHaveURL(/\/cliente$/);
  await expect(page.getByRole('heading', { name: 'Ciao, Cliente.' })).toBeVisible();
  await page.reload();
  await expect(page.getByRole('heading', { name: 'Ciao, Cliente.' })).toBeVisible();
  await page.goto('/admin');
  await expect(page.getByRole('heading', { name: 'Accesso non consentito' })).toBeVisible();
  const clientApi = await browser.newContext();
  const clientAuth = await login(clientApi.request, clientEmail, password);
  expect((await clientApi.request.get('/api/utenti', { headers: { Authorization: `Bearer ${clientAuth.accessToken}` } })).status()).toBe(403);

  const admin = await login(request, adminEmail, adminPassword);
  const adminHeaders = { Authorization: `Bearer ${admin.accessToken}` };
  const adminContext = await browser.newContext();
  const adminPage = await adminContext.newPage();
  await adminPage.goto('/login');
  await adminPage.getByLabel('Email', { exact: true }).fill(adminEmail);
  await adminPage.getByLabel('Password', { exact: true }).fill(adminPassword);
  await adminPage.getByRole('button', { name: 'Accedi', exact: true }).click();
  await expect(adminPage).toHaveURL(/\/admin$/);
  await adminPage.goto('/admin/istruttori');
  await adminPage.getByRole('button', { name: 'Nuovo', exact: true }).click();
  await adminPage.getByLabel('Nome', { exact: true }).fill('Istruttore');
  await adminPage.getByLabel('Cognome', { exact: true }).fill(suffix);
  await adminPage.getByLabel('Email', { exact: true }).fill(instructorEmail);
  await adminPage.getByLabel('Password iniziale (8–72 byte)', { exact: true }).fill(password);
  await adminPage.getByRole('button', { name: 'Salva', exact: true }).click();
  await expect(adminPage.getByText('Dati salvati.', { exact: true })).toBeVisible();
  const users = await (await request.get('/api/utenti', { headers: adminHeaders })).json();
  const instructor = users.find((u: { email: string }) => u.email === instructorEmail);
  expect(instructor).toBeDefined();
  await adminPage.getByRole('link', { name: 'Tariffe', exact: true }).click();
  await adminPage.getByRole('button', { name: 'Nuovo', exact: true }).click();
  await adminPage.getByLabel('Nome', { exact: true }).fill(`Tariffa-${suffix}`);
  await adminPage.getByLabel('Descrizione', { exact: true }).fill('Test E2E');
  await adminPage.getByLabel('Durata in mesi', { exact: true }).fill('1');
  await adminPage.getByLabel('Prezzo (€)', { exact: true }).fill('100');
  const tariffSaved = adminPage.waitForResponse(r => r.url().endsWith('/api/tariffe-abbonamento') && r.request().method() === 'POST');
  await adminPage.getByRole('button', { name: 'Salva', exact: true }).click();
  const tariffResponse = await tariffSaved;
  expect(tariffResponse.ok()).toBe(true);
  const tariff = await tariffResponse.json();
  await expect(adminPage.getByText('Dati salvati.', { exact: true })).toBeVisible();
  await adminPage.getByRole('link', { name: 'Abbonamenti', exact: true }).click();
  await adminPage.getByRole('button', { name: 'Nuovo', exact: true }).click();
  await select(adminPage, 'Cliente', `Cliente ${suffix}`);
  await select(adminPage, 'Tariffa', `Tariffa-${suffix}`);
  await adminPage.getByLabel('Inizio', { exact: true }).fill(futureDate(0));
  await adminPage.getByLabel('Fine', { exact: true }).fill(futureDate(30));
  const subscriptionSaved = adminPage.waitForResponse(r => r.url().endsWith('/api/abbonamenti') && r.request().method() === 'POST');
  await adminPage.getByRole('button', { name: 'Salva', exact: true }).click();
  const subscriptionResponse = await subscriptionSaved;
  expect(subscriptionResponse.ok()).toBe(true);
  const subscription = await subscriptionResponse.json();
  expect(subscription.tariffaAbbonamentoId).toBe(tariff.id);
  await expect(adminPage.getByText('Dati salvati.', { exact: true })).toBeVisible();
  await adminPage.getByRole('link', { name: 'Pagamenti', exact: true }).click();
  await adminPage.getByRole('button', { name: 'Nuovo', exact: true }).click();
  await select(adminPage, 'Abbonamento', `#${subscription.id} · cliente #${clientLogin.utente.id} · ${futureDate(30)}`);
  await adminPage.getByLabel('Importo (€)', { exact: true }).fill('100');
  await adminPage.getByLabel('Data e ora pagamento', { exact: true }).fill(`${futureDate(0)}T12:00`);
  await adminPage.getByLabel('Note', { exact: true }).fill('Test E2E');
  const paymentSaved = adminPage.waitForResponse(r => r.url().endsWith('/api/pagamenti') && r.request().method() === 'POST');
  await adminPage.getByRole('button', { name: 'Salva', exact: true }).click();
  const paymentResponse = await paymentSaved;
  expect(paymentResponse.ok()).toBe(true);
  await expect(adminPage.getByText('Dati salvati.', { exact: true })).toBeVisible();
  expect((await request.get('/api/corsi', { headers: adminHeaders })).status()).toBe(403);

  const instructorContext = await browser.newContext();
  const instructorAuth = await login(instructorContext.request, instructorEmail, password);
  const instructorHeaders = { Authorization: `Bearer ${instructorAuth.accessToken}` };
  const instructorPage = await instructorContext.newPage();
  await instructorPage.goto('/login');
  await instructorPage.getByLabel('Email', { exact: true }).fill(instructorEmail);
  await instructorPage.getByLabel('Password', { exact: true }).fill(password);
  await instructorPage.getByRole('button', { name: 'Accedi', exact: true }).click();
  await expect(instructorPage).toHaveURL(/\/istruttore$/);
  await instructorPage.getByRole('link', { name: 'Corsi', exact: true }).click();
  await instructorPage.getByRole('button', { name: 'Nuovo', exact: true }).click();
  const weekday = ['DOMENICA', 'LUNEDI', 'MARTEDI', 'MERCOLEDI', 'GIOVEDI', 'VENERDI', 'SABATO'][new Date(futureDate(1) + 'T12:00:00').getDay()];
  await instructorPage.getByLabel('Nome', { exact: true }).fill(`Yoga-${suffix}`);
  await instructorPage.getByLabel('Descrizione', { exact: true }).fill('Corso E2E');
  await instructorPage.getByLabel('Capienza', { exact: true }).fill('5');
  await instructorPage.getByLabel('Inizio', { exact: true }).fill(futureDate(1));
  await instructorPage.getByLabel('Fine', { exact: true }).fill(futureDate(1));
  await instructorPage.getByLabel('Ora inizio', { exact: true }).fill('18:00');
  await instructorPage.getByLabel('Ora fine', { exact: true }).fill('19:00');
  await select(instructorPage, 'Giorni', weekday!);
  await instructorPage.keyboard.press('Escape');
  const courseSaved = instructorPage.waitForResponse(r => r.url().endsWith('/api/corsi') && r.request().method() === 'POST');
  await instructorPage.getByRole('button', { name: 'Salva', exact: true }).click();
  const courseResponse = await courseSaved;
  expect(courseResponse.ok()).toBe(true);
  const course = await courseResponse.json();
  await expect(instructorPage.getByText('Dati salvati.', { exact: true })).toBeVisible();
  await expect(instructorPage.getByRole('cell', { name: `Yoga-${suffix}`, exact: true })).toBeVisible();
  await instructorPage.getByRole('link', { name: 'Schede', exact: true }).click();
  await instructorPage.getByRole('button', { name: 'Nuovo', exact: true }).click();
  await instructorPage.getByLabel('Titolo', { exact: true }).fill(`Scheda-${suffix}`);
  await instructorPage.getByLabel('Descrizione', { exact: true }).fill('Scheda E2E');
  await select(instructorPage, 'Cliente (vuoto per bozza)', `Cliente ${suffix}`);
  await instructorPage.getByRole('checkbox', { name: 'Scheda attiva (richiede un cliente)', exact: true }).check();
  const sheetSaved = instructorPage.waitForResponse(r => r.url().endsWith('/api/schede-allenamento') && r.request().method() === 'POST');
  await instructorPage.getByRole('button', { name: 'Salva', exact: true }).click();
  const sheetResponse = await sheetSaved;
  expect(sheetResponse.ok()).toBe(true);
  const sheet = await sheetResponse.json();
  await expect(instructorPage.getByText('Dati salvati.', { exact: true })).toBeVisible();
  const exerciseResponse = await instructorContext.request.post('/api/esercizi', {
    headers: instructorHeaders, data: { nome: `Squat-${suffix}`, gruppoMuscolare: 'Gambe', descrizione: 'Squat E2E' },
  });
  expect(exerciseResponse.ok()).toBe(true);
  const exercise = await exerciseResponse.json();
  const prescriptionResponse = await instructorContext.request.post('/api/allenamento-esercizi', {
    headers: instructorHeaders, data: { schedaAllenamentoId: sheet.id, esercizioId: exercise.id,
      ordine: 1, serie: 3, ripetizioni: 10, recuperoSecondi: 60, note: 'Tecnica controllata' },
  });
  expect(prescriptionResponse.ok()).toBe(true);
  await instructorPage.goto('/istruttore/corsi');
  await expect(instructorPage.getByRole('cell', { name: `Yoga-${suffix}`, exact: true })).toBeVisible();
  expect((await instructorContext.request.get('/api/pagamenti', { headers: instructorHeaders })).status()).toBe(403);

  await page.goto('/cliente/lezioni');
  const lessonCard = page.locator('article').filter({ has: page.getByRole('heading', { name: `Yoga-${suffix}` }) });
  await expect(lessonCard.getByRole('button', { name: 'Prenota', exact: true })).toBeEnabled();
  await lessonCard.getByRole('button', { name: 'Prenota', exact: true }).click();
  await expect(page.getByText('Prenotazione confermata.', { exact: true })).toBeVisible();
  const lessons = await (await instructorContext.request.get('/api/lezioni', { headers: instructorHeaders })).json();
  const lesson = lessons.find((l: { corsoId: number }) => l.corsoId === course.id);
  expect(lesson).toBeDefined();
  const beforeRelease = await (await clientApi.request.get('/api/profilo/prenotazioni', {
    headers: { Authorization: `Bearer ${clientAuth.accessToken}` },
  })).json();
  const release = await instructorContext.request.post(`/api/lezioni/${lesson.id}/rinuncia`, {
    headers: instructorHeaders, data: {},
  });
  expect(release.ok()).toBe(true);
  const substituteEmail = `sostituto-${suffix}@example.com`;
  const substituteResponse = await request.post('/api/utenti', { headers: adminHeaders, data: {
    nome: 'Sostituto', cognome: suffix, email: substituteEmail, password,
    ruolo: 'ISTRUTTORE', stato: 'ATTIVO', dataRegistrazione: futureDate(0),
  } });
  expect(substituteResponse.ok()).toBe(true);
  const substituteContext = await browser.newContext();
  const substituteAuth = await login(substituteContext.request, substituteEmail, password);
  const takeover = await substituteContext.request.post(`/api/lezioni/${lesson.id}/presa-in-carico`, {
    headers: { Authorization: `Bearer ${substituteAuth.accessToken}` }, data: {},
  });
  expect(takeover.ok()).toBe(true);
  expect((await takeover.json()).istruttoreId).toBe(substituteAuth.utente.id);
  const afterTakeover = await (await clientApi.request.get('/api/profilo/prenotazioni', {
    headers: { Authorization: `Bearer ${clientAuth.accessToken}` },
  })).json();
  expect(afterTakeover).toEqual(beforeRelease);
  expect((await instructorContext.request.put(`/api/lezioni/${lesson.id}`, {
    headers: instructorHeaders, data: { dataLezione: futureDate(1), oraInizio: '18:00:00',
      oraFine: '19:00:00', maxPartecipanti: 5, annullata: false, corsoId: course.id },
  })).status()).toBe(403);
  await page.goto('/cliente/abbonamenti');
  await expect(page.getByText(/Residuo:/)).toBeVisible();
  await page.goto('/cliente/scheda');
  await expect(page.getByRole('heading', { name: `Scheda-${suffix}`, exact: true })).toBeVisible();
  await expect(page.getByText(`Squat-${suffix}`, { exact: true })).toBeVisible();
  await page.goto('/cliente/prenotazioni');
  await expect(page.getByRole('cell', { name: `Yoga-${suffix}`, exact: true })).toBeVisible();
  await page.getByRole('button', { name: 'Cancella prenotazione', exact: true }).click();
  await page.getByRole('button', { name: 'Conferma', exact: true }).click();
  await expect(page.getByText('Prenotazione cancellata.', { exact: true })).toBeVisible();
  await expect(page.getByRole('cell', { name: 'CANCELLATA', exact: true })).toBeVisible();

  await page.setViewportSize({ width: 390, height: 844 });
  await page.goto('/cliente');
  expect(await page.evaluate(() => document.documentElement.scrollWidth <= window.innerWidth)).toBe(true);
  await page.getByRole('button', { name: 'Esci', exact: true }).click();
  await expect(page).toHaveURL(/\/login$/);
  await page.goto('/cliente');
  await expect(page).toHaveURL(/\/login$/);
  expect(course.istruttoreId).toBe(instructor.id);
  await clientApi.close(); await instructorContext.close(); await substituteContext.close(); await adminContext.close();
});
