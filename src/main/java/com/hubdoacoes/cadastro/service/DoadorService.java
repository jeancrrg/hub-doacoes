package com.hubdoacoes.cadastro.service;

import com.hubdoacoes.cadastro.domain.dto.request.CadastrarDoadorRequest;
import com.hubdoacoes.cadastro.domain.entity.Doador;
import com.hubdoacoes.cadastro.domain.mapper.DoadorMapper;
import com.hubdoacoes.cadastro.repository.DoadorRepository;
import org.springframework.stereotype.Service;

@Service
public class DoadorService {

    private final DoadorRepository doadorRepository;
    private final DoadorMapper doadorMapper;

    public DoadorService(DoadorRepository doadorRepository, DoadorMapper doadorMapper) {
        this.doadorRepository = doadorRepository;
        this.doadorMapper = doadorMapper;
    }

    public Doador cadastrar(CadastrarDoadorRequest request) {
        return doadorRepository.save(doadorMapper.toEntity(request));
    }
}
