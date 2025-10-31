package dev.adrianaparaschivei.alertservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties
public class AlertServiceApplication {

  public static void main(String[] args) {
    SpringApplication.run(AlertServiceApplication.class, args);
  }

}
