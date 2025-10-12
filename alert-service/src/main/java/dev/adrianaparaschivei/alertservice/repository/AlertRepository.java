package dev.adrianaparaschivei.alertservice.repository;

import dev.adrianaparaschivei.alertservice.model.entity.Alert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AlertRepository extends JpaRepository<Alert, UUID> {
}
