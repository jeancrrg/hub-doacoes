package com.hubdoacoes.campanha.domain.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "campanha")
public class Campanha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long codigo;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String descricao;

    @Column(nullable = false)
    private LocalDate dataInicio;

    @Column(nullable = false)
    private LocalDate dataFim;

    @Column(nullable = false)
    private Long codigoInstituicao;

    @OneToMany(mappedBy = "campanha", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ItemCampanha> itens = new ArrayList<>();

    protected Campanha() {
    }

    public Campanha(String titulo, String descricao, LocalDate dataInicio, LocalDate dataFim, Long codigoInstituicao) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.codigoInstituicao = codigoInstituicao;
    }

    public void adicionarItem(Long codigoNecessidade, String descricaoItem, int quantidade) {
        ItemCampanha item = new ItemCampanha(this, codigoNecessidade, descricaoItem, quantidade);
        this.itens.add(item);
    }

    public Long getCodigo() {
        return codigo;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public Long getCodigoInstituicao() {
        return codigoInstituicao;
    }

    public List<ItemCampanha> getItens() {
        return itens;
    }
}
