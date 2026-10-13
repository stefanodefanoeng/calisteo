package it.sdf.calisteo.exception;

public class RefreshReplayException extends RuntimeException {
    public RefreshReplayException() {
        super("Sessione revocata");
    }
}
