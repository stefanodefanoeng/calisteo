package it.sdf.calisteo.exception;

public class RateLimitExceededException extends RuntimeException {
    public RateLimitExceededException() {
        super("Troppe richieste. Riprova più tardi.");
    }
}
