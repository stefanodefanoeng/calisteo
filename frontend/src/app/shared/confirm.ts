import { Component, inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';

@Component({
  imports: [MatDialogModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>Conferma operazione</h2>
    <mat-dialog-content>{{ message }}</mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button [mat-dialog-close]="false" cdkFocusInitial>Annulla</button>
      <button mat-flat-button [mat-dialog-close]="true">Conferma</button>
    </mat-dialog-actions>
  `,
})
export class Confirm {
  readonly message: string = inject(MAT_DIALOG_DATA);
}
