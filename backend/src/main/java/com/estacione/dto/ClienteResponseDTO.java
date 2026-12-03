package com.estacione.dto;

public record ClienteResponseDTO(
        Long id,
        String nome,
        String email,
        String telefone
) {
}
