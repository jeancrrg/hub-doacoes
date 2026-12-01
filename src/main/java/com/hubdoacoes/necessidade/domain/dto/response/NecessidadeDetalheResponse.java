package com.hubdoacoes.necessidade.domain.dto.response;

import com.hubdoacoes.necessidade.domain.entity.Categoria;
import com.hubdoacoes.necessidade.domain.entity.StatusNecessidade;
import com.hubdoacoes.necessidade.domain.entity.UnidadeMedida;

public record NecessidadeDetalheResponse(
        Long codigo,
        String item,
        String descricao,
        Categoria categoria,
        UnidadeMedida unidade,
        int quantidadeNecessaria,
        int quantidadeAtendida,
        int quantidadeRestante,
        StatusNecessidade status,
        InstituicaoResumoResponse instituicao,
        OrientacoesResponse orientacoes
) {
}
