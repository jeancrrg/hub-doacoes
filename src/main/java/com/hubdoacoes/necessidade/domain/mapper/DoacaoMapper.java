package com.hubdoacoes.necessidade.domain.mapper;

import com.hubdoacoes.necessidade.domain.dto.response.DoacaoInstituicaoResponse;
import com.hubdoacoes.necessidade.domain.dto.response.DoacaoResponse;
import com.hubdoacoes.necessidade.domain.entity.Doacao;
import com.hubdoacoes.necessidade.domain.dto.DoacaoComNomeDoador;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DoacaoMapper {

    DoacaoResponse toResponse(Doacao doacao);

    @Mapping(target = ".", source = "doacao")
    @Mapping(target = "doador", source = "nomeDoador")
    DoacaoInstituicaoResponse toInstituicaoResponse(DoacaoComNomeDoador dados);
}
