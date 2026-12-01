package com.hubdoacoes.cadastro.service;

import com.hubdoacoes.cadastro.domain.dto.request.CadastrarInstituicaoRequest;
import com.hubdoacoes.cadastro.domain.entity.InstituicaoReceptora;
import com.hubdoacoes.cadastro.domain.mapper.InstituicaoMapper;
import com.hubdoacoes.cadastro.repository.InstituicaoRepository;
import org.springframework.stereotype.Service;

@Service
public class InstituicaoService {

    private final InstituicaoRepository instituicaoRepository;
    private final InstituicaoMapper instituicaoMapper;

    public InstituicaoService(InstituicaoRepository instituicaoRepository, InstituicaoMapper instituicaoMapper) {
        this.instituicaoRepository = instituicaoRepository;
        this.instituicaoMapper = instituicaoMapper;
    }

    public InstituicaoReceptora cadastrar(CadastrarInstituicaoRequest request) {
        return instituicaoRepository.save(instituicaoMapper.toEntity(request));
    }
}
