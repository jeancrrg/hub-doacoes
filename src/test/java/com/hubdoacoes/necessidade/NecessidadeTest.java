package com.hubdoacoes.necessidade;

import com.hubdoacoes.necessidade.domain.entity.Categoria;
import com.hubdoacoes.necessidade.domain.entity.Doacao;
import com.hubdoacoes.necessidade.domain.entity.Necessidade;
import com.hubdoacoes.necessidade.domain.entity.StatusDoacao;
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

    private void doarEConfirmar(Necessidade necessidade, int quantidade) {
        Doacao doacao = necessidade.registrarDoacao(7L, quantidade);
        necessidade.confirmarDoacao(doacao);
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
    void encerrarParcialmenteAtendida_mudaParaEncerradaPreservandoQuantidades() {
        Necessidade necessidade = nova(10);
        doarEConfirmar(necessidade, 4);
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
        doarEConfirmar(necessidade, 10);
        assertThat(necessidade.getStatus()).isEqualTo(StatusNecessidade.ATENDIDA);
        assertThatThrownBy(necessidade::encerrar).isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    void doacaoPendente_naoAlteraQuantidadeAtendida() {
        Necessidade necessidade = nova(10);
        Doacao doacao = necessidade.registrarDoacao(7L, 4);
        assertThat(doacao.getStatus()).isEqualTo(StatusDoacao.PENDENTE);
        assertThat(necessidade.getQuantidadeAtendida()).isZero();
        assertThat(necessidade.getStatus()).isEqualTo(StatusNecessidade.ABERTA);
    }

    @Test
    void confirmar_incrementaAtendidaEReavaliaStatus() {
        Necessidade necessidade = nova(10);
        doarEConfirmar(necessidade, 3);
        assertThat(necessidade.getQuantidadeAtendida()).isEqualTo(3);
        assertThat(necessidade.getQuantidadeRestante()).isEqualTo(7);
        assertThat(necessidade.getStatus()).isEqualTo(StatusNecessidade.PARCIALMENTE_ATENDIDA);
        doarEConfirmar(necessidade, 7);
        assertThat(necessidade.getQuantidadeAtendida()).isEqualTo(10);
        assertThat(necessidade.getQuantidadeRestante()).isZero();
        assertThat(necessidade.getStatus()).isEqualTo(StatusNecessidade.ATENDIDA);
    }

    @Test
    void confirmarGuardaDataDeConfirmacaoEStatusConfirmada() {
        Necessidade necessidade = nova(10);
        Doacao doacao = necessidade.registrarDoacao(7L, 4);
        necessidade.confirmarDoacao(doacao);
        assertThat(doacao.getStatus()).isEqualTo(StatusDoacao.CONFIRMADA);
        assertThat(doacao.getDataConfirmacao()).isNotNull();
    }

    @Test
    void quantidadeDeDoacaoZeroOuNegativa_rejeita() {
        Necessidade necessidade = nova(10);
        assertThatThrownBy(() -> necessidade.registrarDoacao(7L, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> necessidade.registrarDoacao(7L, -1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void necessidadeEncerradaOuAtendida_rejeitaNovaDoacao() {
        Necessidade encerrada = nova(10);
        encerrada.encerrar();
        assertThatThrownBy(() -> encerrada.registrarDoacao(7L, 1)).isInstanceOf(RegraDeNegocioException.class);
        Necessidade atendida = nova(10);
        doarEConfirmar(atendida, 10);
        assertThatThrownBy(() -> atendida.registrarDoacao(7L, 1)).isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    void encerradaAntesDaConfirmacao_rejeitaSemAlterarQuantidades() {
        Necessidade necessidade = nova(10);
        Doacao doacao = necessidade.registrarDoacao(7L, 4);
        necessidade.encerrar();
        assertThatThrownBy(() -> necessidade.confirmarDoacao(doacao)).isInstanceOf(RegraDeNegocioException.class);
        assertThat(necessidade.getQuantidadeAtendida()).isZero();
        assertThat(doacao.getStatus()).isEqualTo(StatusDoacao.PENDENTE);
    }

    @Test
    void excesso_meta10_doacoes8e5_atendida13_restanteZero_statusAtendida() {
        Necessidade necessidade = nova(10);
        Doacao primeira = necessidade.registrarDoacao(7L, 8);
        Doacao segunda = necessidade.registrarDoacao(8L, 5);
        necessidade.confirmarDoacao(primeira);
        necessidade.confirmarDoacao(segunda);
        assertThat(necessidade.getQuantidadeAtendida()).isEqualTo(13);
        assertThat(necessidade.getQuantidadeRestante()).isZero();
        assertThat(necessidade.getStatus()).isEqualTo(StatusNecessidade.ATENDIDA);
    }

    @Test
    void confirmarDuasVezes_rejeitaSemSomarDeNovo() {
        Necessidade necessidade = nova(10);
        Doacao doacao = necessidade.registrarDoacao(7L, 4);
        necessidade.confirmarDoacao(doacao);
        assertThatThrownBy(() -> necessidade.confirmarDoacao(doacao)).isInstanceOf(RegraDeNegocioException.class);
        assertThat(necessidade.getQuantidadeAtendida()).isEqualTo(4);
    }

    @Test
    void confirmarDoacaoDeOutraNecessidade_rejeita() {
        Necessidade necessidade = nova(10);
        Doacao alheia = nova(10).registrarDoacao(7L, 4);
        assertThatThrownBy(() -> necessidade.confirmarDoacao(alheia)).isInstanceOf(IllegalArgumentException.class);
    }
}
