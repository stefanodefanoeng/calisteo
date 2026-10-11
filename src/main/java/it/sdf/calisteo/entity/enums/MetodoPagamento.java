package it.sdf.calisteo.entity.enums;

/**
 * Definisce i metodi accettati per registrare un pagamento; ad esempio,
 * {@code BANCOMAT} indica un versamento effettuato con carta di debito.
 */
public enum MetodoPagamento {
    CONTANTI,
    BANCOMAT,
    CARTA,
    BONIFICO,
    SATISPAY
}
