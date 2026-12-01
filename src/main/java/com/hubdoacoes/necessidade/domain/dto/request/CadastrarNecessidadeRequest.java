package com.hubdoacoes.necessidade.domain.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CadastrarNecessidadeRequest(
        @NotBlank String descricao,
        @NotBlank String categoria,
        @Positive int quantidadeNecessaria,
        @NotNull Long codigoInstituicao
) {
}
