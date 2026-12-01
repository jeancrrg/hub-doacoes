package com.hubdoacoes.cadastro.domain.mapper;

import com.hubdoacoes.cadastro.CadastroConsulta.InstituicaoPublica;
import com.hubdoacoes.cadastro.domain.dto.request.CadastrarInstituicaoRequest;
import com.hubdoacoes.cadastro.domain.dto.request.EnderecoDTO;
import com.hubdoacoes.cadastro.domain.dto.response.InstituicaoResponse;
import com.hubdoacoes.cadastro.domain.entity.Endereco;
import com.hubdoacoes.cadastro.domain.entity.InstituicaoReceptora;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface InstituicaoMapper {

    InstituicaoReceptora toEntity(CadastrarInstituicaoRequest request, String senhaHash);

    Endereco toEntity(EnderecoDTO endereco);

    InstituicaoResponse toResponse(InstituicaoReceptora instituicao);

    @Mapping(target = "bairro", source = "endereco.bairro")
    @Mapping(target = "endereco", source = "endereco")
    @Mapping(target = "horarios", source = "horariosRecebimento")
    @Mapping(target = "orientacoes", source = "orientacoesRecebimento")
    InstituicaoPublica toPublica(InstituicaoReceptora instituicao);

    default String formatar(Endereco endereco) {
        return "%s, %s - %s, %s/%s".formatted(endereco.getLogradouro(), endereco.getNumero(),
                endereco.getBairro(), endereco.getCidade(), endereco.getSiglaEstado());
    }
}
