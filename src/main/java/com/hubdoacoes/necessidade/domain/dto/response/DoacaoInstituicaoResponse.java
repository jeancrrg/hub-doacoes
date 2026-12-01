package com.hubdoacoes.necessidade.domain.dto.response;

import com.hubdoacoes.necessidade.domain.entity.StatusDoacao;

import java.time.LocalDate;

public record DoacaoInstituicaoResponse(
        Long codigo,
        int quantidadeDoada,
        LocalDate dataDoacao,
        LocalDate dataConfirmacao,
        StatusDoacao status,
        String doador
) {
}
