package it.sdf.calisteo.entity.enums;

/**
 * Indica la condizione anagrafica di un cliente; ad esempio,
 * {@code IN_SCADENZA} segnala un abbonamento prossimo al termine.
 */
public enum StatoCliente {
    ATTIVO,
    IN_SCADENZA,
    SCADUTO,
    SOSPESO
}
