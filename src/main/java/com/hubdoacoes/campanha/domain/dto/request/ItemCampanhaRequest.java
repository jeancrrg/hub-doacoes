package com.hubdoacoes.campanha.domain.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemCampanhaRequest(
        @NotNull Long codigoNecessidade,
        @NotBlank String descricao,
        @Positive int quantidade
) {
}
