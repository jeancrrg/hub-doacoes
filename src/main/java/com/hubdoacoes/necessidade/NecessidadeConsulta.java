package com.hubdoacoes.necessidade;

import java.util.Optional;

public interface NecessidadeConsulta {

    Optional<NecessidadeResumo> buscar(Long codigo);

    record NecessidadeResumo(Long codigo, Long codigoInstituicao) {
    }
}
