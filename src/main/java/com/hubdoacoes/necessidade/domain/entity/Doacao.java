package com.hubdoacoes.necessidade.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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

    @Column(nullable = false)
    private Long codigoDoador;

    @Column(nullable = false)
    private Long codigoNecessidade;

    protected Doacao() {
    }

    public Doacao(int quantidadeDoada, Long codigoDoador, Long codigoNecessidade) {
        this.quantidadeDoada = quantidadeDoada;
        this.dataDoacao = LocalDate.now();
        this.codigoDoador = codigoDoador;
        this.codigoNecessidade = codigoNecessidade;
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

    public Long getCodigoDoador() {
        return codigoDoador;
    }

    public Long getCodigoNecessidade() {
        return codigoNecessidade;
    }
}
