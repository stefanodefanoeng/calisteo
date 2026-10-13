package it.sdf.calisteo.exception;

public class LoginFailedException extends RuntimeException {
    public LoginFailedException() {
        super("Credenziali non valide");
    }
}
