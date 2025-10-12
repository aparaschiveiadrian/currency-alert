package dev.adrianaparaschivei.alertservice.exception;

public class CryptoAssetNotFoundException extends RuntimeException{
  public CryptoAssetNotFoundException() {
    super();
  }

  public CryptoAssetNotFoundException(String message, Throwable cause) {
    super(message, cause);
  }

  public CryptoAssetNotFoundException(Throwable cause) {
    super(cause);
  }

  protected CryptoAssetNotFoundException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
    super(message, cause, enableSuppression, writableStackTrace);
  }

  public CryptoAssetNotFoundException(String message) {
    super(message);
  }
}
