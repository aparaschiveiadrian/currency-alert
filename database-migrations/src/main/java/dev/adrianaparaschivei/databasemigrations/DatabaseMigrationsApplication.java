package dev.adrianaparaschivei.databasemigrations;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Centralized database migrations application.
 * This application runs all Flyway migrations for the Currency Alert microservices.
 * The application will automatically exit after migrations are complete.
 */
@SpringBootApplication
@Slf4j
public class DatabaseMigrationsApplication {

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(DatabaseMigrationsApplication.class);
        // Run migrations and exit
        app.run(args);
        log.info("Database migrations completed successfully!");
        System.exit(0);
    }
}

