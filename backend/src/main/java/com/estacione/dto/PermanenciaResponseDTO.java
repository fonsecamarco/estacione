package com.estacione.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PermanenciaResponseDTO(
        Long id,
        Long veiculoId,
        LocalDateTime entrada,
        LocalDateTime saida,
        BigDecimal valor
) {
}
