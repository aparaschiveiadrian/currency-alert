package dev.adrianaparaschivei.rateservice.service.impl;

import dev.adrianaparaschivei.rateservice.model.dto.CryptoAssetResponseDto;
import dev.adrianaparaschivei.rateservice.model.entity.CryptoAsset;
import dev.adrianaparaschivei.rateservice.repository.CryptoAssetRepository;
import dev.adrianaparaschivei.rateservice.service.CryptoAssetService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CryptoAssetServiceImpl implements CryptoAssetService {

    private final CryptoAssetRepository repository;

    @Override
    public Page<CryptoAssetResponseDto> getAllAssets(Pageable pageable) {
        return repository.findAll(pageable)
                .map(this::mapToDto);
    }

    @Override
    public CryptoAssetResponseDto getAssetBySymbol(String symbol) {
        return repository.findByCode(symbol)
                .map(this::mapToDto)
                .orElseThrow(() -> new EntityNotFoundException("Asset not found: " + symbol));
    }

    @Override
    public Page<CryptoAssetResponseDto> searchAssets(String query, Pageable pageable) {
        return repository.searchAssets(query, pageable)
                .map(this::mapToDto);
    }

    private CryptoAssetResponseDto mapToDto(CryptoAsset entity) {
        return new CryptoAssetResponseDto(
                entity.getId(),
                entity.getCode(),
                entity.getName(),
                entity.getPriceUsd(),
                entity.getUpdatedAt());
    }
}
