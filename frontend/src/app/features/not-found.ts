import { Component, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';

@Component({
  imports: [RouterLink, MatButtonModule],
  template: `<section class="card"><h1>{{ forbidden ? 'Accesso non consentito' : 'Pagina non trovata' }}</h1>
    <p>{{ forbidden ? 'Questa area non è disponibile per il tuo ruolo.' : 'Controlla l’indirizzo o torna alla pagina iniziale.' }}</p>
    <a mat-flat-button routerLink="/">Torna alla home</a></section>`,
})
export class NotFoundPage {
  readonly forbidden = inject(ActivatedRoute).snapshot.data['forbidden'] === true;
}
