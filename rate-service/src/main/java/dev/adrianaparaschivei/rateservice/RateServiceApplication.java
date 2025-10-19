package dev.adrianaparaschivei.rateservice;

import dev.adrianaparaschivei.rateservice.config.ExternalApiConfigProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableConfigurationProperties(ExternalApiConfigProperties.class)
@EnableScheduling
public class RateServiceApplication {

  public static void main(String[] args) {
    SpringApplication.run(RateServiceApplication.class, args);
  }

}
