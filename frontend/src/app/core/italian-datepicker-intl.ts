import { MatDatepickerIntl } from '@angular/material/datepicker';

export function italianDatepickerLabels(): MatDatepickerIntl {
  const labels = new MatDatepickerIntl();
  labels.calendarLabel = 'Calendario';
  labels.openCalendarLabel = 'Apri calendario';
  labels.closeCalendarLabel = 'Chiudi calendario';
  labels.prevMonthLabel = 'Mese precedente';
  labels.nextMonthLabel = 'Mese successivo';
  labels.prevYearLabel = 'Anno precedente';
  labels.nextYearLabel = 'Anno successivo';
  labels.prevMultiYearLabel = 'Periodo precedente';
  labels.nextMultiYearLabel = 'Periodo successivo';
  labels.switchToMonthViewLabel = 'Scegli il mese';
  labels.switchToMultiYearViewLabel = 'Scegli anno e mese';
  return labels;
}
