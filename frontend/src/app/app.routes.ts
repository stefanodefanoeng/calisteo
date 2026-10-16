import { Routes } from '@angular/router';
import { roleGuard } from './core/auth.guard';
import { Role } from './core/models';

const resource = () => import('./features/resource').then(m => m.ResourcePage);
const dashboard = () => import('./features/dashboard').then(m => m.DashboardPage);
const client = () => import('./features/client').then(m => m.ClientPage);
const orphans = () => import('./features/orphans').then(m => m.OrphansPage);
const allRoles: Role[] = ['AMMINISTRATORE', 'ISTRUTTORE', 'CLIENTE'];
export const routes: Routes = [
  { path: '', title: 'Calisteo · Corsi e allenamenti', loadComponent: () => import('./features/public').then(m => m.PublicPage) },
  { path: 'login', title: 'Accedi · Calisteo', loadComponent: () => import('./features/login').then(m => m.LoginPage) },
  { path: 'registrazione', title: 'Registrati · Calisteo', data: { registration: true }, loadComponent: () => import('./features/login').then(m => m.LoginPage) },
  { path: 'profilo', title: 'Il mio profilo · Calisteo', canActivate: [roleGuard], data: { roles: allRoles }, loadComponent: () => import('./features/profile').then(m => m.ProfilePage) },
  {
    path: 'admin', canActivate: [roleGuard], data: { roles: ['AMMINISTRATORE'] }, children: [
      { path: '', title: 'Amministrazione · Calisteo', loadComponent: dashboard },
      { path: 'da-assegnare', title: 'Elementi da assegnare · Calisteo', loadComponent: orphans },
      ...['clienti', 'istruttori', 'amministratori', 'tariffe', 'abbonamenti', 'pagamenti', 'prenotazioni'].map(key => ({
        path: key, title: `${key} · Calisteo`, data: { resource: key }, loadComponent: resource,
      })),
      { path: 'schede', title: 'Schede · Calisteo', data: { resource: 'schede-admin' }, loadComponent: resource },
      { path: 'esercizi', title: 'Esercizi · Calisteo', data: { resource: 'esercizi-admin' }, loadComponent: resource },
    ],
  },
  {
    path: 'istruttore', canActivate: [roleGuard], data: { roles: ['ISTRUTTORE'] }, children: [
      { path: '', title: 'Area istruttore · Calisteo', loadComponent: dashboard },
      { path: 'da-assegnare', title: 'Elementi da assegnare · Calisteo', loadComponent: orphans },
      { path: 'schede/:id/esercizi', title: 'Esercizi scheda · Calisteo', data: { resource: 'prescrizioni' }, loadComponent: resource },
      ...['corsi', 'lezioni', 'prenotazioni', 'disponibili', 'schede', 'esercizi'].map(key => ({
        path: key, title: `${key} · Calisteo`, data: { resource: key }, loadComponent: resource,
      })),
    ],
  },
  {
    path: 'cliente', canActivate: [roleGuard], data: { roles: ['CLIENTE'] }, children: [
      { path: '', title: 'Area cliente · Calisteo', loadComponent: dashboard },
      ...['lezioni', 'prenotazioni', 'abbonamenti', 'scheda'].map(key => ({
        path: key, title: `${key} · Calisteo`, data: { mode: key }, loadComponent: client,
      })),
    ],
  },
  { path: 'accesso-negato', loadComponent: () => import('./features/not-found').then(m => m.NotFoundPage), data: { forbidden: true } },
  { path: '**', loadComponent: () => import('./features/not-found').then(m => m.NotFoundPage) },
];
