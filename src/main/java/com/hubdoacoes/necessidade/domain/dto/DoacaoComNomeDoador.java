package com.hubdoacoes.necessidade.domain.dto;

import com.hubdoacoes.necessidade.domain.entity.Doacao;

public record DoacaoComNomeDoador(Doacao doacao, String nomeDoador) {
}
