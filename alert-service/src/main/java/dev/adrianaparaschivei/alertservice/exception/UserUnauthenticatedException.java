package dev.adrianaparaschivei.alertservice.exception;

public class UserUnauthenticatedException extends RuntimeException{
  public UserUnauthenticatedException() {
    super();
  }

  public UserUnauthenticatedException(String message, Throwable cause) {
    super(message, cause);
  }

  public UserUnauthenticatedException(Throwable cause) {
    super(cause);
  }

  protected UserUnauthenticatedException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
    super(message, cause, enableSuppression, writableStackTrace);
  }

  public UserUnauthenticatedException(String message) {
    super(message);
  }
}
