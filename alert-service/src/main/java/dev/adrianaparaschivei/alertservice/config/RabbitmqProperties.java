package dev.adrianaparaschivei.alertservice.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "rabbitmq")
public class RabbitmqProperties {

  private Exchange exchange = new Exchange();
  private Queue queue = new Queue();
  private RoutingKey routingKey = new RoutingKey();

  @Data
  public static class Exchange {
    private String alertTriggered;
  }

  @Data
  public static class Queue {
    private String alertTriggered;
  }

  @Data
  public static class RoutingKey {
    private String alertTriggered;
  }
}