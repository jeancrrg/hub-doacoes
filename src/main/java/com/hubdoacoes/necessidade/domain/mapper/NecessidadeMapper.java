package com.hubdoacoes.necessidade.domain.mapper;

import com.hubdoacoes.cadastro.CadastroConsulta.InstituicaoPublica;
import com.hubdoacoes.necessidade.domain.dto.request.CadastrarNecessidadeRequest;
import com.hubdoacoes.necessidade.domain.dto.response.InstituicaoResumoResponse;
import com.hubdoacoes.necessidade.domain.dto.response.MinhasNecessidadesResponse;
import com.hubdoacoes.necessidade.domain.dto.response.NecessidadeDetalheResponse;
import com.hubdoacoes.necessidade.domain.dto.response.NecessidadeInstituicaoResponse;
import com.hubdoacoes.necessidade.domain.dto.response.NecessidadePublicaResponse;
import com.hubdoacoes.necessidade.domain.dto.response.OrientacoesResponse;
import com.hubdoacoes.necessidade.domain.entity.Necessidade;
import com.hubdoacoes.necessidade.domain.dto.MinhasNecessidades;
import com.hubdoacoes.necessidade.domain.dto.NecessidadeComInstituicao;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface NecessidadeMapper {

    Necessidade toEntity(CadastrarNecessidadeRequest request, Long codigoInstituicao);

    NecessidadeInstituicaoResponse toInstituicaoResponse(Necessidade necessidade);

    @Mapping(target = ".", source = "necessidade")
    @Mapping(target = "instituicao", source = "instituicao")
    NecessidadePublicaResponse toPublicaResponse(NecessidadeComInstituicao dados);

    @Mapping(target = ".", source = "necessidade")
    @Mapping(target = "instituicao", source = "instituicao")
    @Mapping(target = "orientacoes", source = "instituicao")
    NecessidadeDetalheResponse toDetalheResponse(NecessidadeComInstituicao dados);

    InstituicaoResumoResponse toResumo(InstituicaoPublica instituicao);

    @Mapping(target = "condicoes", source = "orientacoes")
    OrientacoesResponse toOrientacoes(InstituicaoPublica instituicao);

    @Mapping(target = "total", expression = "java(minhas.necessidades().size())")
    MinhasNecessidadesResponse toMinhasResponse(MinhasNecessidades minhas);
}
