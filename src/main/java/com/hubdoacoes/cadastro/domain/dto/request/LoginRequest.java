package com.hubdoacoes.cadastro.domain.dto.request;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank String email,
        @NotBlank String senha
) {
    public LoginRequest {
        email = email == null ? null : email.trim().toLowerCase();
    }
}
