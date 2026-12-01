package com.hubdoacoes.necessidade.service;

import com.hubdoacoes.cadastro.CadastroConsulta.InstituicaoPublica;
import com.hubdoacoes.necessidade.domain.entity.Necessidade;

public record NecessidadeComInstituicao(Necessidade necessidade, InstituicaoPublica instituicao) {
}
