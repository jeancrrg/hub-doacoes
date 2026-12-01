package com.hubdoacoes.cadastro.domain.dto.response;

import com.hubdoacoes.cadastro.domain.entity.TipoDoador;

public record DoadorResponse(
        Long codigo,
        String nome,
        TipoDoador tipo,
        String telefone,
        String email
) {
}
