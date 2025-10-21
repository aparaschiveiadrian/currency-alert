package dev.adrianaparaschivei.alertservice.service.impl;

import dev.adrianaparaschivei.alertservice.model.event.CryptoPriceUpdatedEvent;
import dev.adrianaparaschivei.alertservice.service.AlertCheckService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertCheckServiceImpl implements AlertCheckService {
  @Override
  public void checkAlertsForPriceUpdates(CryptoPriceUpdatedEvent event) {

  }
}
