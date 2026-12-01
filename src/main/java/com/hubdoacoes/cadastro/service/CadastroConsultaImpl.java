package com.hubdoacoes.cadastro.service;

import com.hubdoacoes.cadastro.CadastroConsulta;
import com.hubdoacoes.cadastro.repository.DoadorRepository;
import com.hubdoacoes.cadastro.repository.InstituicaoRepository;
import org.springframework.stereotype.Service;

@Service
public class CadastroConsultaImpl implements CadastroConsulta {

    private final DoadorRepository doadorRepository;
    private final InstituicaoRepository instituicaoRepository;

    public CadastroConsultaImpl(DoadorRepository doadorRepository, InstituicaoRepository instituicaoRepository) {
        this.doadorRepository = doadorRepository;
        this.instituicaoRepository = instituicaoRepository;
    }

    @Override
    public boolean existeDoador(Long codigo) {
        return doadorRepository.existsById(codigo);
    }

    @Override
    public boolean existeInstituicao(Long codigo) {
        return instituicaoRepository.existsById(codigo);
    }
}
