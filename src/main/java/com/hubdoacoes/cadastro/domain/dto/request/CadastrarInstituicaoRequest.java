package com.hubdoacoes.cadastro.domain.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CadastrarInstituicaoRequest(
        @NotBlank String nome,
        @NotBlank String telefone,
        @NotNull @Valid EnderecoDTO endereco,
        @NotBlank String nomeResponsavel,
        @NotBlank String contatoResponsavel
) {
}
