package com.hubdoacoes.campanha.service;

import com.hubdoacoes.cadastro.CadastroConsulta;
import com.hubdoacoes.campanha.domain.dto.request.ItemCampanhaRequest;
import com.hubdoacoes.campanha.domain.dto.request.PublicarCampanhaRequest;
import com.hubdoacoes.campanha.domain.entity.Campanha;
import com.hubdoacoes.campanha.repository.CampanhaRepository;
import com.hubdoacoes.necessidade.NecessidadeConsulta;
import com.hubdoacoes.necessidade.NecessidadeConsulta.NecessidadeResumo;
import com.hubdoacoes.shared.exception.AcessoNegadoException;
import com.hubdoacoes.campanha.domain.mapper.CampanhaMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hubdoacoes.shared.exception.RecursoNaoEncontradoException;

/** Módulo congelado no MVP (ver plano): sem evolução; rotas bloqueadas na segurança. */
@Service
public class CampanhaService {

    private final CampanhaRepository campanhaRepository;
    private final CadastroConsulta cadastroConsulta;
    private final NecessidadeConsulta necessidadeConsulta;
    private final CampanhaMapper campanhaMapper;

    public CampanhaService(CampanhaRepository campanhaRepository,
                            CadastroConsulta cadastroConsulta,
                            NecessidadeConsulta necessidadeConsulta,
                            CampanhaMapper campanhaMapper) {
        this.campanhaRepository = campanhaRepository;
        this.cadastroConsulta = cadastroConsulta;
        this.necessidadeConsulta = necessidadeConsulta;
        this.campanhaMapper = campanhaMapper;
    }

    @Transactional
    public Campanha publicar(PublicarCampanhaRequest request) {
        if (!cadastroConsulta.existeInstituicao(request.codigoInstituicao())) {
            throw new RecursoNaoEncontradoException("Instituição não encontrada: " + request.codigoInstituicao());
        }

        if (request.dataFim().isBefore(request.dataInicio())) {
            throw new IllegalArgumentException("dataFim não pode ser anterior a dataInicio");
        }

        Campanha campanha = campanhaMapper.toEntity(request);

        for (ItemCampanhaRequest itemRequest : request.itens()) {
            NecessidadeResumo necessidade = necessidadeConsulta.buscar(itemRequest.codigoNecessidade())
                    .orElseThrow(() -> new RecursoNaoEncontradoException(
                            "Necessidade não encontrada: " + itemRequest.codigoNecessidade()));

            if (!necessidade.codigoInstituicao().equals(request.codigoInstituicao())) {
                throw new AcessoNegadoException(
                        "Necessidade " + necessidade.codigo() + " não pertence à instituição informada");
            }

            campanha.adicionarItem(necessidade.codigo(), itemRequest.descricao(), itemRequest.quantidade());
        }

        return campanhaRepository.save(campanha);
    }
}
