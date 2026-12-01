package com.hubdoacoes.cadastro.service;

import com.hubdoacoes.cadastro.CadastroConsulta;
import com.hubdoacoes.cadastro.domain.entity.Doador;
import com.hubdoacoes.cadastro.domain.mapper.InstituicaoMapper;
import com.hubdoacoes.cadastro.repository.DoadorRepository;
import com.hubdoacoes.cadastro.repository.InstituicaoRepository;
import com.hubdoacoes.shared.busca.PadraoLike;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CadastroConsultaImpl implements CadastroConsulta {

    private final DoadorRepository doadorRepository;
    private final InstituicaoRepository instituicaoRepository;
    private final InstituicaoMapper instituicaoMapper;

    public CadastroConsultaImpl(DoadorRepository doadorRepository, InstituicaoRepository instituicaoRepository,
                                InstituicaoMapper instituicaoMapper) {
        this.doadorRepository = doadorRepository;
        this.instituicaoRepository = instituicaoRepository;
        this.instituicaoMapper = instituicaoMapper;
    }

    @Override
    public boolean existeDoador(Long codigo) {
        return doadorRepository.existsById(codigo);
    }

    @Override
    public boolean existeInstituicao(Long codigo) {
        return instituicaoRepository.existsById(codigo);
    }

    @Override
    public Set<Long> codigosInstituicoesPorNomeOuBairro(String texto) {
        String padrao = PadraoLike.contendo(texto);
        if (padrao == null) {
            return Set.of();
        }
        return new HashSet<>(instituicaoRepository.findCodigosPorNomeOuBairro(padrao));
    }

    @Override
    public Map<Long, String> nomesDosDoadores(Collection<Long> codigos) {
        return doadorRepository.findAllById(codigos).stream()
                .collect(Collectors.toMap(Doador::getCodigo, Doador::getNome));
    }

    @Override
    public Map<Long, InstituicaoPublica> instituicoesPublicas(Collection<Long> codigos) {
        return instituicaoRepository.findAllById(codigos).stream()
                .map(instituicaoMapper::toPublica)
                .collect(Collectors.toMap(InstituicaoPublica::codigo, Function.identity()));
    }
}
