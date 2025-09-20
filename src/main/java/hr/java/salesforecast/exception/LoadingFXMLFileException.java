package hr.java.salesforecast.exception;

/**
 * Baca se kada se dogodi pogreška kod učitavanja nove scene, tj. FXML datetoke
 */

public class LoadingFXMLFileException extends Exception {
    public LoadingFXMLFileException() {
    }

    public LoadingFXMLFileException(String message) {
        super(message);
    }

    public LoadingFXMLFileException(String message, Throwable cause) {
        super(message, cause);
    }

    public LoadingFXMLFileException(Throwable cause) {
        super(cause);
    }

    public LoadingFXMLFileException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
