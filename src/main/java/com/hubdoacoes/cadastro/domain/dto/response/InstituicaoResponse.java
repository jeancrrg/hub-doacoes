package com.hubdoacoes.cadastro.domain.dto.response;

import com.hubdoacoes.cadastro.domain.dto.request.EnderecoDTO;

public record InstituicaoResponse(
        Long codigo,
        String nome,
        String telefone,
        EnderecoDTO endereco,
        String nomeResponsavel
) {
}
