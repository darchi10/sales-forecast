package hr.java.salesforecast.exception;

/**
 * Baca se kada se dogodi pogreška kod rada sa datotekama npr. pisanje ili čitanje sadržaja iz datoteke.
 */

public class FileAccessException extends RuntimeException {
    public FileAccessException() {
    }

    public FileAccessException(String message) {
        super(message);
    }

    public FileAccessException(String message, Throwable cause) {
        super(message, cause);
    }

    public FileAccessException(Throwable cause) {
        super(cause);
    }

    public FileAccessException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
