package com.hubdoacoes.necessidade;

import com.hubdoacoes.necessidade.domain.entity.Categoria;
import com.hubdoacoes.necessidade.domain.entity.Necessidade;
import com.hubdoacoes.necessidade.domain.entity.StatusNecessidade;
import com.hubdoacoes.necessidade.domain.entity.UnidadeMedida;
import com.hubdoacoes.shared.exception.RegraDeNegocioException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NecessidadeTest {

    private Necessidade nova(int quantidade) {
        return new Necessidade("Arroz", "Arroz tipo 1", Categoria.ALIMENTOS, quantidade, UnidadeMedida.KG, 1L);
    }

    @Test
    void novaNecessidade_comecaAbertaComAtendidaZero() {
        Necessidade necessidade = nova(100);
        assertThat(necessidade.getStatus()).isEqualTo(StatusNecessidade.ABERTA);
        assertThat(necessidade.getQuantidadeAtendida()).isZero();
        assertThat(necessidade.getQuantidadeRestante()).isEqualTo(100);
        assertThat(necessidade.estaDisponivel()).isTrue();
    }

    @Test
    void quantidadeZeroOuNegativa_rejeita() {
        assertThatThrownBy(() -> nova(0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> nova(-5)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void encerrarAberta_mudaParaEncerradaEDeixaDeEstarDisponivel() {
        Necessidade necessidade = nova(10);
        necessidade.encerrar();
        assertThat(necessidade.getStatus()).isEqualTo(StatusNecessidade.ENCERRADA);
        assertThat(necessidade.estaDisponivel()).isFalse();
    }

    @Test
    void encerrarParcialmenteAtendida_mudaParaEncerrada() {
        Necessidade necessidade = nova(10);
        necessidade.registrarRecebimento(4);
        assertThat(necessidade.getStatus()).isEqualTo(StatusNecessidade.PARCIALMENTE_ATENDIDA);
        necessidade.encerrar();
        assertThat(necessidade.getStatus()).isEqualTo(StatusNecessidade.ENCERRADA);
        assertThat(necessidade.getQuantidadeAtendida()).isEqualTo(4);
    }

    @Test
    void encerrarJaEncerrada_lancaRegraDeNegocio() {
        Necessidade necessidade = nova(10);
        necessidade.encerrar();
        assertThatThrownBy(necessidade::encerrar).isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    void encerrarAtendida_lancaRegraDeNegocio() {
        Necessidade necessidade = nova(10);
        necessidade.registrarRecebimento(10);
        assertThat(necessidade.getStatus()).isEqualTo(StatusNecessidade.ATENDIDA);
        assertThatThrownBy(necessidade::encerrar).isInstanceOf(RegraDeNegocioException.class);
    }
}
