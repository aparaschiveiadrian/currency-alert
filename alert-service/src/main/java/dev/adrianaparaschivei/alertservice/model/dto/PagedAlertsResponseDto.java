package dev.adrianaparaschivei.alertservice.model.dto;

import java.util.List;

public record PagedAlertsResponseDto(List<AlertResponseDto> alerts,
                                     int currentPage,
                                     int totalPages,
                                     long totalElements,
                                     int pageSize,
                                     boolean hasNext,
                                     boolean hasPrevious) {
}
