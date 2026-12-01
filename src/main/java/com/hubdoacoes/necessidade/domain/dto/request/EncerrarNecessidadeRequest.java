package com.hubdoacoes.necessidade.domain.dto.request;

import jakarta.validation.constraints.NotNull;

public record EncerrarNecessidadeRequest(
        @NotNull Long codigoInstituicao
) {
}
