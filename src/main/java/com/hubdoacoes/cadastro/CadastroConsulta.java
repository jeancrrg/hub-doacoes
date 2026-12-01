package com.hubdoacoes.cadastro;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public interface CadastroConsulta {

    boolean existeDoador(Long codigo);

    boolean existeInstituicao(Long codigo);

    Set<Long> codigosInstituicoesPorNomeOuBairro(String texto);

    Map<Long, InstituicaoPublica> instituicoesPublicas(Collection<Long> codigos);

    Map<Long, String> nomesDosDoadores(Collection<Long> codigos);

    record InstituicaoPublica(Long codigo, String nome, String bairro, String endereco,
                              String telefone, String horarios, String orientacoes) {
    }
}
