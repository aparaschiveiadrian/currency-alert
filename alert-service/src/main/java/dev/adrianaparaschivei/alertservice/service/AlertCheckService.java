package dev.adrianaparaschivei.alertservice.service;

import dev.adrianaparaschivei.alertservice.model.event.CryptoPriceUpdatedEvent;

public interface AlertCheckService {
  void checkAlertsForPriceUpdates(CryptoPriceUpdatedEvent event);
}
