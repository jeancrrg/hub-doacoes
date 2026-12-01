package com.hubdoacoes.necessidade.domain.dto.response;

import java.util.List;

public record MinhasNecessidadesResponse(
        long abertas,
        long atendidas,
        long total,
        List<NecessidadeInstituicaoResponse> necessidades
) {
}
