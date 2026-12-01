package com.hubdoacoes.necessidade.service;

import com.hubdoacoes.necessidade.NecessidadeConsulta;
import com.hubdoacoes.necessidade.repository.NecessidadeRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class NecessidadeConsultaImpl implements NecessidadeConsulta {

    private final NecessidadeRepository necessidadeRepository;

    public NecessidadeConsultaImpl(NecessidadeRepository necessidadeRepository) {
        this.necessidadeRepository = necessidadeRepository;
    }

    @Override
    public Optional<NecessidadeResumo> buscar(Long codigo) {
        return necessidadeRepository.findById(codigo)
                .map(n -> new NecessidadeResumo(n.getCodigo(), n.getCodigoInstituicao()));
    }
}
