package com.hubdoacoes.necessidade.domain.dto.response;

import java.time.LocalDate;

public record DoacaoResponse(
        Long codigo,
        int quantidadeDoada,
        LocalDate dataDoacao,
        Long codigoDoador,
        Long codigoNecessidade
) {
}
