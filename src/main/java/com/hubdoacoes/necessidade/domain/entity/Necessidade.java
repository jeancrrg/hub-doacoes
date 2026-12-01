package com.hubdoacoes.necessidade.domain.entity;

import com.hubdoacoes.necessidade.domain.enums.Categoria;
import com.hubdoacoes.necessidade.domain.enums.StatusNecessidade;
import com.hubdoacoes.necessidade.domain.enums.UnidadeMedida;
import com.hubdoacoes.shared.exception.RecursoNaoEncontradoException;
import com.hubdoacoes.shared.exception.RegraDeNegocioException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "necessidade")
public class Necessidade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long codigo;

    @Column(nullable = false)
    private String item;

    @Column(nullable = false)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Categoria categoria;

    @Column(nullable = false)
    private int quantidadeNecessaria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UnidadeMedida unidade;

    @Column(nullable = false)
    private int quantidadeAtendida;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusNecessidade status;

    @Column(nullable = false)
    private Long codigoInstituicao;

    @OneToMany(mappedBy = "necessidade", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dataDoacao DESC, codigo DESC")
    private List<Doacao> doacoes = new ArrayList<>();

    protected Necessidade() {
    }

    public Necessidade(String item, String descricao, Categoria categoria, int quantidadeNecessaria,
                       UnidadeMedida unidade, Long codigoInstituicao) {
        if (quantidadeNecessaria <= 0) {
            throw new IllegalArgumentException("A quantidade necessária deve ser maior que zero");
        }
        this.item = item;
        this.descricao = descricao;
        this.categoria = categoria;
        this.quantidadeNecessaria = quantidadeNecessaria;
        this.unidade = unidade;
        this.quantidadeAtendida = 0;
        this.status = StatusNecessidade.ABERTA;
        this.codigoInstituicao = codigoInstituicao;
    }

    public boolean estaDisponivel() {
        return status == StatusNecessidade.ABERTA || status == StatusNecessidade.PARCIALMENTE_ATENDIDA;
    }

    public boolean pertenceA(Long codigoDaInstituicao) {
        return codigoInstituicao.equals(codigoDaInstituicao);
    }

    public void encerrar() {
        if (!estaDisponivel()) {
            throw new RegraDeNegocioException("Somente necessidades Aberta ou Parcialmente Atendida podem ser encerradas");
        }
        this.status = StatusNecessidade.ENCERRADA;
    }

    public Doacao registrarDoacao(Long codigoDoador, int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade doada deve ser maior que zero");
        }
        if (!estaDisponivel()) {
            throw new RegraDeNegocioException("Esta necessidade não está mais disponível para doações");
        }
        Doacao doacao = new Doacao(this, codigoDoador, quantidade);
        doacoes.add(doacao);
        return doacao;
    }

    public Doacao buscarDoacao(Long codigoDoacao) {
        return doacoes.stream()
                .filter(d -> codigoDoacao.equals(d.getCodigo()))
                .findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException("Doação não encontrada: " + codigoDoacao));
    }

    public void confirmarDoacao(Doacao doacao) {
        if (!doacoes.contains(doacao)) {
            throw new IllegalArgumentException("A doação informada não pertence a esta necessidade");
        }
        if (!estaDisponivel()) {
            throw new RegraDeNegocioException("Esta necessidade não aceita mais confirmações de recebimento");
        }
        doacao.confirmar();
        this.quantidadeAtendida += doacao.getQuantidadeDoada();
        reavaliarStatus();
    }

    private void reavaliarStatus() {
        if (quantidadeAtendida >= quantidadeNecessaria) {
            this.status = StatusNecessidade.ATENDIDA;
        } else if (quantidadeAtendida > 0) {
            this.status = StatusNecessidade.PARCIALMENTE_ATENDIDA;
        } else {
            this.status = StatusNecessidade.ABERTA;
        }
    }

    public int getQuantidadeRestante() {
        return Math.max(0, quantidadeNecessaria - quantidadeAtendida);
    }

    public Long getCodigo() {
        return codigo;
    }

    public String getItem() {
        return item;
    }

    public String getDescricao() {
        return descricao;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public int getQuantidadeNecessaria() {
        return quantidadeNecessaria;
    }

    public UnidadeMedida getUnidade() {
        return unidade;
    }

    public int getQuantidadeAtendida() {
        return quantidadeAtendida;
    }

    public StatusNecessidade getStatus() {
        return status;
    }

    public Long getCodigoInstituicao() {
        return codigoInstituicao;
    }

    public List<Doacao> getDoacoes() {
        return Collections.unmodifiableList(doacoes);
    }
}
