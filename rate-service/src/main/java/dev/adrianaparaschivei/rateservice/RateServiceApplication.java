package dev.adrianaparaschivei.rateservice;

import dev.adrianaparaschivei.rateservice.main.config.ExternalApiConfigProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(ExternalApiConfigProperties.class)
public class RateServiceApplication {

  public static void main(String[] args) {
    SpringApplication.run(RateServiceApplication.class, args);
  }

}
