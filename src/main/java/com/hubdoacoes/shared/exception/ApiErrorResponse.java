package com.hubdoacoes.shared.exception;

import java.util.List;

/** Contrato de erro da API: {status, mensagem, erros:[{campo, mensagem}]}. */
public record ApiErrorResponse(int status, String mensagem, List<Erro> erros) {

    public record Erro(String campo, String mensagem) {
    }

    public static ApiErrorResponse of(int status, String mensagem) {
        return new ApiErrorResponse(status, mensagem, List.of());
    }

    public static ApiErrorResponse of(int status, String mensagem, List<Erro> erros) {
        return new ApiErrorResponse(status, mensagem, erros);
    }
}
