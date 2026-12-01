package com.hubdoacoes.cadastro.service;

import com.hubdoacoes.cadastro.domain.dto.request.CadastrarInstituicaoRequest;
import com.hubdoacoes.cadastro.domain.entity.InstituicaoReceptora;
import com.hubdoacoes.cadastro.domain.mapper.InstituicaoMapper;
import com.hubdoacoes.cadastro.repository.InstituicaoRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InstituicaoService {

    private final InstituicaoRepository instituicaoRepository;
    private final InstituicaoMapper instituicaoMapper;
    private final PasswordEncoder passwordEncoder;
    private final EmailUnicoValidador emailUnicoValidador;

    InstituicaoService(InstituicaoRepository instituicaoRepository, InstituicaoMapper instituicaoMapper,
                       PasswordEncoder passwordEncoder, EmailUnicoValidador emailUnicoValidador) {
        this.instituicaoRepository = instituicaoRepository;
        this.instituicaoMapper = instituicaoMapper;
        this.passwordEncoder = passwordEncoder;
        this.emailUnicoValidador = emailUnicoValidador;
    }

    @Transactional
    public InstituicaoReceptora cadastrar(CadastrarInstituicaoRequest request) {
        emailUnicoValidador.garantirLivre(request.email());
        String senhaHash = passwordEncoder.encode(request.senha());
        return instituicaoRepository.save(instituicaoMapper.toEntity(request, senhaHash));
    }
}
