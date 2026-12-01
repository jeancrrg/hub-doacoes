package com.hubdoacoes.necessidade.domain.mapper;

import com.hubdoacoes.necessidade.domain.dto.request.RegistrarDoacaoRequest;
import com.hubdoacoes.necessidade.domain.dto.response.DoacaoResponse;
import com.hubdoacoes.necessidade.domain.entity.Doacao;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DoacaoMapper {

    @Mapping(target = "quantidadeDoada", source = "request.quantidade")
    @Mapping(target = "codigoNecessidade", source = "codigoNecessidade")
    Doacao toEntity(RegistrarDoacaoRequest request, Long codigoNecessidade);

    DoacaoResponse toResponse(Doacao doacao);
}
