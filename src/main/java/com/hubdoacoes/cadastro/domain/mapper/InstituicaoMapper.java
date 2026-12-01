package com.hubdoacoes.cadastro.domain.mapper;

import com.hubdoacoes.cadastro.domain.dto.request.CadastrarInstituicaoRequest;
import com.hubdoacoes.cadastro.domain.dto.request.EnderecoDTO;
import com.hubdoacoes.cadastro.domain.dto.response.InstituicaoResponse;
import com.hubdoacoes.cadastro.domain.entity.Endereco;
import com.hubdoacoes.cadastro.domain.entity.InstituicaoReceptora;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface InstituicaoMapper {

    InstituicaoReceptora toEntity(CadastrarInstituicaoRequest request);

    Endereco toEntity(EnderecoDTO endereco);

    EnderecoDTO toDto(Endereco endereco);

    InstituicaoResponse toResponse(InstituicaoReceptora instituicao);
}
