package com.hubdoacoes.necessidade.domain.dto.response;

import com.hubdoacoes.necessidade.domain.entity.StatusNecessidade;

public record NecessidadeResponse(
        Long codigo,
        String descricao,
        String categoria,
        int quantidadeNecessaria,
        int quantidadeAtendida,
        int quantidadeRestante,
        StatusNecessidade status,
        Long codigoInstituicao
) {
}
