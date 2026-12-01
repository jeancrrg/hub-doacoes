package com.hubdoacoes.cadastro;

/** Interface pública do módulo cadastro: único ponto de acesso para outros módulos. */
public interface CadastroConsulta {

    boolean existeDoador(Long codigo);

    boolean existeInstituicao(Long codigo);
}
