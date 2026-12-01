package com.hubdoacoes.necessidade.domain.dto.request;

import jakarta.validation.constraints.Positive;

public record RegistrarDoacaoRequest(
        @Positive(message = "deve ser maior que zero") int quantidade
) {
}
