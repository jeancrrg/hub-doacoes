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
    private String descricao;

    @Column(nullable = false)
    private String categoria;

    @Column(nullable = false)
    private int quantidadeNecessaria;

    @Column(nullable = false)
    private int quantidadeAtendida;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusNecessidade status;

    @Column(nullable = false)
    private Long codigoInstituicao;

    protected Necessidade() {
    }

    public Necessidade(String descricao, String categoria, int quantidadeNecessaria, Long codigoInstituicao) {
        this.descricao = descricao;
        this.categoria = categoria;
        this.quantidadeNecessaria = quantidadeNecessaria;
        this.quantidadeAtendida = 0;
        this.status = StatusNecessidade.ABERTA;
        this.codigoInstituicao = codigoInstituicao;
    }

    public void editar(String descricao, String categoria, int quantidadeNecessaria) {
        if (status != StatusNecessidade.ABERTA && status != StatusNecessidade.PARCIALMENTE_ATENDIDA) {
            throw new RegraDeNegocioException("Somente necessidades Aberta ou Parcialmente Atendida podem ser editadas");
        }
        if (quantidadeNecessaria < quantidadeAtendida) {
            throw new IllegalArgumentException(
                    "A quantidade necessária não pode ser reduzida para um valor menor que a quantidade já atendida");
        }
        this.descricao = descricao;
        this.categoria = categoria;
        this.quantidadeNecessaria = quantidadeNecessaria;
        reavaliarStatus();
    }

    public void encerrar() {
        if (status != StatusNecessidade.ABERTA && status != StatusNecessidade.PARCIALMENTE_ATENDIDA) {
            throw new RegraDeNegocioException("Somente necessidades Aberta ou Parcialmente Atendida podem ser encerradas");
        }
        this.status = StatusNecessidade.ENCERRADA;
    }

    public void registrarRecebimento(int quantidadeRecebida) {
        if (quantidadeRecebida <= 0) {
            throw new IllegalArgumentException("A quantidade recebida deve ser maior que zero");
        }
        if (status != StatusNecessidade.ABERTA && status != StatusNecessidade.PARCIALMENTE_ATENDIDA) {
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

    public String getDescricao() {
        return descricao;
    }

    public String getCategoria() {
        return categoria;
    }

    public int getQuantidadeNecessaria() {
        return quantidadeNecessaria;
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
