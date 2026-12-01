package com.hubdoacoes.necessidade.domain.entity;

import com.hubdoacoes.shared.exception.RegraDeNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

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

    public void registrarRecebimento(int quantidadeRecebida) {
        if (quantidadeRecebida <= 0) {
            throw new IllegalArgumentException("A quantidade recebida deve ser maior que zero");
        }
        if (!estaDisponivel()) {
            throw new RegraDeNegocioException("Somente necessidades Aberta ou Parcialmente Atendida podem receber doações");
        }
        this.quantidadeAtendida = Math.min(quantidadeNecessaria, quantidadeAtendida + quantidadeRecebida);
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
}
