package dev.adrianaparaschivei.rateservice.service;

import dev.adrianaparaschivei.rateservice.model.dto.CryptoAssetResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CryptoAssetService {
    Page<CryptoAssetResponseDto> getAllAssets(Pageable pageable);

    CryptoAssetResponseDto getAssetBySymbol(String symbol);

    Page<CryptoAssetResponseDto> searchAssets(String query, Pageable pageable);
}
