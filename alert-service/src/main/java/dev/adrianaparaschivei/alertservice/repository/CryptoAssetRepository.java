package dev.adrianaparaschivei.alertservice.repository;

import dev.adrianaparaschivei.alertservice.model.entity.CryptoAsset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CryptoAssetRepository extends JpaRepository<CryptoAsset, UUID> {
}