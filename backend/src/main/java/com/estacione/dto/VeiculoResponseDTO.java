package com.estacione.dto;

public record VeiculoResponseDTO(
        Long id,
        String placa,
        String modelo,
        String cor,
        Integer ano,
        Long clienteId
) {
}
