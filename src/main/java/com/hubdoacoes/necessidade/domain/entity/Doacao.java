package com.hubdoacoes.necessidade.domain.entity;

import com.hubdoacoes.necessidade.domain.enums.StatusDoacao;
import com.hubdoacoes.shared.exception.RegraDeNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "doacao")
public class Doacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long codigo;

    @Column(nullable = false)
    private int quantidadeDoada;

    @Column(nullable = false)
    private LocalDate dataDoacao;

    private LocalDate dataConfirmacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusDoacao status;

    @Column(nullable = false)
    private Long codigoDoador;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codigo_necessidade", nullable = false)
    private Necessidade necessidade;

    protected Doacao() {
    }

    Doacao(Necessidade necessidade, Long codigoDoador, int quantidadeDoada) {
        this.necessidade = necessidade;
        this.codigoDoador = codigoDoador;
        this.quantidadeDoada = quantidadeDoada;
        this.dataDoacao = LocalDate.now();
        this.status = StatusDoacao.PENDENTE;
    }

    void confirmar() {
        if (status == StatusDoacao.CONFIRMADA) {
            throw new RegraDeNegocioException("Esta doação já teve o recebimento confirmado");
        }
        this.status = StatusDoacao.CONFIRMADA;
        this.dataConfirmacao = LocalDate.now();
    }

    public Long getCodigo() {
        return codigo;
    }

    public int getQuantidadeDoada() {
        return quantidadeDoada;
    }

    public LocalDate getDataDoacao() {
        return dataDoacao;
    }

    public LocalDate getDataConfirmacao() {
        return dataConfirmacao;
    }

    public StatusDoacao getStatus() {
        return status;
    }

    public Long getCodigoDoador() {
        return codigoDoador;
    }
}
