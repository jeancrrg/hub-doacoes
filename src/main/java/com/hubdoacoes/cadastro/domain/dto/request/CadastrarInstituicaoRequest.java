package com.hubdoacoes.cadastro.domain.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CadastrarInstituicaoRequest(
        @NotBlank String nome,
        @NotBlank String telefone,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, max = 72, message = "deve ter de 8 a 72 caracteres") String senha,
        @NotNull @Valid EnderecoDTO endereco,
        @NotBlank @Size(max = 500) String orientacoesRecebimento,
        @NotBlank String horariosRecebimento
) {
    public CadastrarInstituicaoRequest {
        email = email == null ? null : email.trim().toLowerCase();
    }
}
