package dev.adrianaparaschivei.rateservice.repository;

import dev.adrianaparaschivei.rateservice.model.entity.CryptoAsset;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CryptoAssetRepository extends JpaRepository<CryptoAsset, UUID> {
  @Query("SELECT c.code FROM CryptoAsset c")
  List<String> findAllCodes();

  Optional<CryptoAsset> findByCode(String code);

  @Query("SELECT c FROM CryptoAsset c WHERE lower(c.code) LIKE lower(concat('%', :query, '%')) OR lower(c.name) LIKE lower(concat('%', :query, '%'))")
  Page<CryptoAsset> searchAssets(String query,
                                 org.springframework.data.domain.Pageable pageable);
}
