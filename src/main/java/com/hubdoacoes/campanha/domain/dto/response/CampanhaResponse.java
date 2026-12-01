package com.hubdoacoes.campanha.domain.dto.response;

import java.time.LocalDate;
import java.util.List;

public record CampanhaResponse(
        Long codigo,
        String titulo,
        String descricao,
        LocalDate dataInicio,
        LocalDate dataFim,
        Long codigoInstituicao,
        List<ItemResponse> itens
) {
    public record ItemResponse(Long codigo, Long codigoNecessidade, String descricao, int quantidade) {
    }
}
