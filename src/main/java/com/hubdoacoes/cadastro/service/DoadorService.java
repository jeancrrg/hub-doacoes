package com.hubdoacoes.cadastro.service;

import com.hubdoacoes.cadastro.domain.dto.request.CadastrarDoadorRequest;
import com.hubdoacoes.cadastro.domain.entity.Doador;
import com.hubdoacoes.cadastro.domain.mapper.DoadorMapper;
import com.hubdoacoes.cadastro.repository.DoadorRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DoadorService {

    private final DoadorRepository doadorRepository;
    private final DoadorMapper doadorMapper;
    private final PasswordEncoder passwordEncoder;
    private final EmailUnicoValidador emailUnicoValidador;

    DoadorService(DoadorRepository doadorRepository, DoadorMapper doadorMapper,
                  PasswordEncoder passwordEncoder, EmailUnicoValidador emailUnicoValidador) {
        this.doadorRepository = doadorRepository;
        this.doadorMapper = doadorMapper;
        this.passwordEncoder = passwordEncoder;
        this.emailUnicoValidador = emailUnicoValidador;
    }

    @Transactional
    public Doador cadastrar(CadastrarDoadorRequest request) {
        emailUnicoValidador.garantirLivre(request.email());
        String senhaHash = passwordEncoder.encode(request.senha());
        return doadorRepository.save(doadorMapper.toEntity(request, senhaHash));
    }
}
