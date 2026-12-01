package com.hubdoacoes.cadastro.domain.mapper;

import com.hubdoacoes.cadastro.domain.dto.request.CadastrarDoadorRequest;
import com.hubdoacoes.cadastro.domain.dto.response.DoadorResponse;
import com.hubdoacoes.cadastro.domain.entity.Doador;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DoadorMapper {

    Doador toEntity(CadastrarDoadorRequest request, String senhaHash);

    DoadorResponse toResponse(Doador doador);
}
