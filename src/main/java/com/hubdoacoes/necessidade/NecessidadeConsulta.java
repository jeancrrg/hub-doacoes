package com.hubdoacoes.necessidade;

import java.util.Optional;

/** Interface pública do módulo necessidade: único ponto de acesso para outros módulos. */
public interface NecessidadeConsulta {

    Optional<NecessidadeResumo> buscar(Long codigo);

    record NecessidadeResumo(Long codigo, Long codigoInstituicao) {
    }
}
