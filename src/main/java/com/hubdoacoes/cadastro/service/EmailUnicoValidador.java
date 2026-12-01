package com.hubdoacoes.cadastro.service;

import com.hubdoacoes.cadastro.repository.DoadorRepository;
import com.hubdoacoes.cadastro.repository.InstituicaoRepository;
import com.hubdoacoes.shared.exception.RegraDeNegocioException;
import org.springframework.stereotype.Component;

@Component
class EmailUnicoValidador {

    private final DoadorRepository doadorRepository;
    private final InstituicaoRepository instituicaoRepository;

    EmailUnicoValidador(DoadorRepository doadorRepository, InstituicaoRepository instituicaoRepository) {
        this.doadorRepository = doadorRepository;
        this.instituicaoRepository = instituicaoRepository;
    }

    void garantirLivre(String email) {
        if (doadorRepository.existsByEmail(email) || instituicaoRepository.existsByEmail(email)) {
            throw new RegraDeNegocioException("E-mail já cadastrado.");
        }
    }
}
