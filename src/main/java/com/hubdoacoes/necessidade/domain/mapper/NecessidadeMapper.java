package com.hubdoacoes.necessidade.domain.mapper;

import com.hubdoacoes.necessidade.domain.dto.request.CadastrarNecessidadeRequest;
import com.hubdoacoes.necessidade.domain.dto.response.NecessidadeResponse;
import com.hubdoacoes.necessidade.domain.entity.Necessidade;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface NecessidadeMapper {

    Necessidade toEntity(CadastrarNecessidadeRequest request);

    NecessidadeResponse toResponse(Necessidade necessidade);
}
