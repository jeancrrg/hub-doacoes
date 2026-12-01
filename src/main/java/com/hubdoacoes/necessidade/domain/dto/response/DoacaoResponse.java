package com.hubdoacoes.necessidade.domain.dto.response;

import com.hubdoacoes.necessidade.domain.entity.StatusDoacao;

import java.time.LocalDate;

public record DoacaoResponse(
        Long codigo,
        int quantidadeDoada,
        LocalDate dataDoacao,
        StatusDoacao status
) {
}
