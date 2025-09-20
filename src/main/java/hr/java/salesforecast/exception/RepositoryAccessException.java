package hr.java.salesforecast.exception;

/**
 * Baca se kod pogrešaka s pristupom repozitoriju (npr. rad s bazom podataka, problem s otvaranjem datoteka
 * te bilo kakvim drugim iznimkama vezanim za repozitorij).
 */

public class RepositoryAccessException extends RuntimeException {
    public RepositoryAccessException() {
    }

    public RepositoryAccessException(String message) {
        super(message);
    }

    public RepositoryAccessException(String message, Throwable cause) {
        super(message, cause);
    }

    public RepositoryAccessException(Throwable cause) {
        super(cause);
    }

    public RepositoryAccessException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
