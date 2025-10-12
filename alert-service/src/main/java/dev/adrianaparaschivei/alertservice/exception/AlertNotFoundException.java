package dev.adrianaparaschivei.alertservice.exception;

public class AlertNotFoundException extends RuntimeException{
  public AlertNotFoundException() {
    super();
  }

  public AlertNotFoundException(String message, Throwable cause) {
    super(message, cause);
  }

  public AlertNotFoundException(Throwable cause) {
    super(cause);
  }

  protected AlertNotFoundException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
    super(message, cause, enableSuppression, writableStackTrace);
  }

  public AlertNotFoundException(String message) {
    super(message);
  }
}
