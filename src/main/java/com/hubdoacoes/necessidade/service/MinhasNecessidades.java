package com.hubdoacoes.necessidade.service;

import com.hubdoacoes.necessidade.domain.entity.Necessidade;

import java.util.List;

public record MinhasNecessidades(List<Necessidade> necessidades, long abertas, long atendidas) {
}
