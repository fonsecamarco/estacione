package com.estacione.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PermanenciaRequestDTO {

    @NotNull(message = "O id do veículo é obrigatório")
    private Long veiculoId;
}
