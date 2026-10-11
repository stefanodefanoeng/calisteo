package it.sdf.calisteo.exception;

/** Eccezione per segnalare che una risorsa viola un vincolo di unicità. */
public class DuplicateResourceException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DuplicateResourceException(String message) {
        super(message);
    }

    public DuplicateResourceException(String message, Throwable cause) {
        super(message, cause);
    }
}
