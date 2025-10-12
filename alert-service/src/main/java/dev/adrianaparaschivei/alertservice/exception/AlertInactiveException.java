package dev.adrianaparaschivei.alertservice.exception;

public class AlertInactiveException extends RuntimeException{
  public AlertInactiveException() {
    super();
  }

  public AlertInactiveException(String message, Throwable cause) {
    super(message, cause);
  }

  public AlertInactiveException(Throwable cause) {
    super(cause);
  }

  protected AlertInactiveException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
    super(message, cause, enableSuppression, writableStackTrace);
  }

  public AlertInactiveException(String message) {
    super(message);
  }
}
