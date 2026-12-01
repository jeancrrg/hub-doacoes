package com.hubdoacoes.necessidade.domain.dto;

import com.hubdoacoes.cadastro.CadastroConsulta.InstituicaoPublica;
import com.hubdoacoes.necessidade.domain.entity.Necessidade;

public record NecessidadeComInstituicao(Necessidade necessidade, InstituicaoPublica instituicao) {
}
