package com.hubdoacoes.necessidade.domain.dto.request;

import com.hubdoacoes.necessidade.domain.entity.Categoria;
import com.hubdoacoes.necessidade.domain.entity.UnidadeMedida;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CadastrarNecessidadeRequest(
        @NotBlank @Size(max = 100) String item,
        @NotBlank @Size(max = 255) String descricao,
        @NotNull Categoria categoria,
        @Positive(message = "deve ser maior que zero") int quantidadeNecessaria,
        @NotNull UnidadeMedida unidade
) {
}
