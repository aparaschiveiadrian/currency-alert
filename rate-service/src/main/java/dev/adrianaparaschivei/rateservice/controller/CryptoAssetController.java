package dev.adrianaparaschivei.rateservice.controller;

import dev.adrianaparaschivei.rateservice.model.dto.CryptoAssetResponseDto;
import dev.adrianaparaschivei.rateservice.service.CryptoAssetService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/assets")
@RequiredArgsConstructor
public class CryptoAssetController {

    private final CryptoAssetService service;

    @GetMapping
    public ResponseEntity<Page<CryptoAssetResponseDto>> getAllAssets(
            @PageableDefault(size = 20, sort = "code") Pageable pageable) {
        return ResponseEntity.ok(service.getAllAssets(pageable));
    }

    @GetMapping("/{symbol}")
    public ResponseEntity<CryptoAssetResponseDto> getAssetBySymbol(@PathVariable String symbol) {
        return ResponseEntity.ok(service.getAssetBySymbol(symbol));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<CryptoAssetResponseDto>> searchAssets(
            @RequestParam String query,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(service.searchAssets(query, pageable));
    }
}
