package com.hubdoacoes.cadastro.domain.dto.request;

import com.hubdoacoes.cadastro.domain.entity.TipoDoador;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CadastrarDoadorRequest(
        @NotBlank @Size(max = 100) String nome,
        @NotNull TipoDoador tipo,
        @NotBlank @Size(max = 30) String telefone,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 8, max = 72, message = "deve ter de 8 a 72 caracteres") String senha
) {
    public CadastrarDoadorRequest {
        email = email == null ? null : email.trim().toLowerCase();
    }
}
