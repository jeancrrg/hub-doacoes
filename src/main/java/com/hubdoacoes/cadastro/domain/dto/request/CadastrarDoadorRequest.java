package com.hubdoacoes.cadastro.domain.dto.request;

import com.hubdoacoes.cadastro.domain.entity.TipoDoador;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CadastrarDoadorRequest(
        @NotBlank String nome,
        @NotNull TipoDoador tipo,
        @NotBlank String telefone,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, max = 72, message = "deve ter de 8 a 72 caracteres") String senha
) {
    public CadastrarDoadorRequest {
        email = email == null ? null : email.trim().toLowerCase();
    }
}
