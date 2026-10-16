import { Component, inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';

export interface ConfirmData {
  message: string;
  details?: string[];
  allowed?: boolean;
  reason?: string | null;
}

@Component({
  imports: [MatDialogModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>Conferma operazione</h2>
    <mat-dialog-content>
      <p>{{ message }}</p>
      @if (details.length) {
        <ul>@for (detail of details; track detail) { <li>{{ detail }}</li> }</ul>
      }
      @if (reason) { <p class="error" role="alert">{{ reason }}</p> }
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button [mat-dialog-close]="false" cdkFocusInitial>Annulla</button>
      <button mat-flat-button [mat-dialog-close]="true" [disabled]="!allowed">Conferma</button>
    </mat-dialog-actions>
  `,
})
export class Confirm {
  readonly data: string | ConfirmData = inject(MAT_DIALOG_DATA);
  readonly message = typeof this.data === 'string' ? this.data : this.data.message;
  readonly details = typeof this.data === 'string' ? [] : this.data.details ?? [];
  readonly reason = typeof this.data === 'string' ? null : this.data.reason ?? null;
  readonly allowed = typeof this.data === 'string' || this.data.allowed !== false;
}
