package com.hubdoacoes.cadastro.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "instituicao_receptora")
public class InstituicaoReceptora {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long codigo;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String telefone;

    @Embedded
    private Endereco endereco;

    // RN02: toda instituição deve possuir um responsável vinculado.
    @Column(nullable = false)
    private String nomeResponsavel;

    @Column(nullable = false)
    private String contatoResponsavel;

    protected InstituicaoReceptora() {
    }

    public InstituicaoReceptora(String nome, String telefone, Endereco endereco,
                                 String nomeResponsavel, String contatoResponsavel) {
        this.nome = nome;
        this.telefone = telefone;
        this.endereco = endereco;
        this.nomeResponsavel = nomeResponsavel;
        this.contatoResponsavel = contatoResponsavel;
    }

    public Long getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public String getNomeResponsavel() {
        return nomeResponsavel;
    }

    public String getContatoResponsavel() {
        return contatoResponsavel;
    }
}
