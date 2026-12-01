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

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String senhaHash;

    @Embedded
    private Endereco endereco;

    @Column(nullable = false, length = 500)
    private String orientacoesRecebimento;

    @Column(nullable = false)
    private String horariosRecebimento;

    protected InstituicaoReceptora() {
    }

    public InstituicaoReceptora(String nome, String telefone, String email, String senhaHash, Endereco endereco,
                                String orientacoesRecebimento, String horariosRecebimento) {
        this.nome = nome;
        this.telefone = telefone;
        this.email = email;
        this.senhaHash = senhaHash;
        this.endereco = endereco;
        this.orientacoesRecebimento = orientacoesRecebimento;
        this.horariosRecebimento = horariosRecebimento;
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

    public String getEmail() {
        return email;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public String getOrientacoesRecebimento() {
        return orientacoesRecebimento;
    }

    public String getHorariosRecebimento() {
        return horariosRecebimento;
    }
}
