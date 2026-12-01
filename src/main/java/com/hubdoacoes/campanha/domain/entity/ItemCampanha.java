package com.hubdoacoes.campanha.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "item_campanha")
public class ItemCampanha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long codigo;

    @ManyToOne
    @JoinColumn(name = "codigo_campanha", nullable = false)
    private Campanha campanha;

    @Column(nullable = false)
    private Long codigoNecessidade;

    @Column(nullable = false)
    private String descricao;

    @Column(nullable = false)
    private int quantidade;

    protected ItemCampanha() {
    }

    public ItemCampanha(Campanha campanha, Long codigoNecessidade, String descricao, int quantidade) {
        this.campanha = campanha;
        this.codigoNecessidade = codigoNecessidade;
        this.descricao = descricao;
        this.quantidade = quantidade;
    }

    public Long getCodigo() {
        return codigo;
    }

    public Campanha getCampanha() {
        return campanha;
    }

    public Long getCodigoNecessidade() {
        return codigoNecessidade;
    }

    public String getDescricao() {
        return descricao;
    }

    public int getQuantidade() {
        return quantidade;
    }
}
