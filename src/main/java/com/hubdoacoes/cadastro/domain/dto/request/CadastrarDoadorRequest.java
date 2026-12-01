package com.hubdoacoes.cadastro.domain.dto.request;

import com.hubdoacoes.cadastro.domain.entity.TipoDoador;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CadastrarDoadorRequest(
        @NotBlank String nome,
        @NotNull TipoDoador tipo,
        @NotBlank String telefone,
        @NotBlank @Email String email
) {
}
