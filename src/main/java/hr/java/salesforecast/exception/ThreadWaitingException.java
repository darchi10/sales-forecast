package hr.java.salesforecast.exception;

/**
 * Baca se kada dođe do nekog problema prilikom čekanja niti.
 */

public class ThreadWaitingException extends RuntimeException {
  public ThreadWaitingException() {
  }

  public ThreadWaitingException(String message) {
    super(message);
  }

  public ThreadWaitingException(String message, Throwable cause) {
    super(message, cause);
  }

  public ThreadWaitingException(Throwable cause) {
    super(cause);
  }

  public ThreadWaitingException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
    super(message, cause, enableSuppression, writableStackTrace);
  }
}
