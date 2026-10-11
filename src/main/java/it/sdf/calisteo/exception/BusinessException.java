package it.sdf.calisteo.exception;

/** Eccezione per segnalare una violazione di una regola applicativa. */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
