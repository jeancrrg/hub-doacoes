package com.hubdoacoes.cadastro.domain.entity;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Embeddable
public class Endereco {

    @NotBlank
    private String logradouro;

    @NotBlank
    private String numero;

    @NotBlank
    private String cidade;

    @NotBlank
    @Size(min = 2, max = 2)
    private String siglaEstado;

    protected Endereco() {
    }

    public Endereco(String logradouro, String numero, String cidade, String siglaEstado) {
        this.logradouro = logradouro;
        this.numero = numero;
        this.cidade = cidade;
        this.siglaEstado = siglaEstado;
    }

    public String getLogradouro() {
        return logradouro;
    }

    public String getNumero() {
        return numero;
    }

    public String getCidade() {
        return cidade;
    }

    public String getSiglaEstado() {
        return siglaEstado;
    }
}
