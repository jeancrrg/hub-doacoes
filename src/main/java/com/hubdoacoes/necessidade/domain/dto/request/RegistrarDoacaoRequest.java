package com.hubdoacoes.necessidade.domain.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RegistrarDoacaoRequest(
        @NotNull Long codigoDoador,
        @NotNull Long codigoInstituicao,
        @Positive int quantidade
) {
}
