package com.hubdoacoes.necessidade.service;

import com.hubdoacoes.cadastro.CadastroConsulta;
import com.hubdoacoes.cadastro.CadastroConsulta.InstituicaoPublica;
import com.hubdoacoes.necessidade.domain.dto.MinhasNecessidades;
import com.hubdoacoes.necessidade.domain.dto.NecessidadeComInstituicao;
import com.hubdoacoes.necessidade.domain.dto.request.CadastrarNecessidadeRequest;
import com.hubdoacoes.necessidade.domain.enums.Categoria;
import com.hubdoacoes.necessidade.domain.entity.Necessidade;
import com.hubdoacoes.necessidade.domain.enums.StatusNecessidade;
import com.hubdoacoes.necessidade.domain.mapper.NecessidadeMapper;
import com.hubdoacoes.necessidade.repository.NecessidadeRepository;
import com.hubdoacoes.shared.busca.PadraoLike;
import com.hubdoacoes.shared.exception.AcessoNegadoException;
import com.hubdoacoes.shared.exception.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class NecessidadeService {

    private static final List<StatusNecessidade> STATUS_DISPONIVEIS =
            List.of(StatusNecessidade.ABERTA, StatusNecessidade.PARCIALMENTE_ATENDIDA);
    private static final Set<Long> NENHUMA_INSTITUICAO = Set.of(-1L);

    private final NecessidadeRepository necessidadeRepository;
    private final CadastroConsulta cadastroConsulta;
    private final NecessidadeMapper necessidadeMapper;

    public NecessidadeService(NecessidadeRepository necessidadeRepository,
                              CadastroConsulta cadastroConsulta,
                              NecessidadeMapper necessidadeMapper) {
        this.necessidadeRepository = necessidadeRepository;
        this.cadastroConsulta = cadastroConsulta;
        this.necessidadeMapper = necessidadeMapper;
    }

    @Transactional
    public Necessidade cadastrar(CadastrarNecessidadeRequest request, Long codigoInstituicao) {
        return necessidadeRepository.save(necessidadeMapper.toEntity(request, codigoInstituicao));
    }

    @Transactional
    public Necessidade encerrar(Long codigo, Long codigoInstituicao) {
        Necessidade necessidade = necessidadeRepository.buscarParaAtualizar(codigo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Necessidade não encontrada: " + codigo));
        if (!necessidade.pertenceA(codigoInstituicao)) {
            throw new AcessoNegadoException("Esta necessidade pertence a outra instituição.");
        }
        necessidade.encerrar();
        return necessidade;
    }

    @Transactional(readOnly = true)
    public List<NecessidadeComInstituicao> listarDisponiveis(String busca, Categoria categoria) {
        String padrao = PadraoLike.contendo(busca);
        Set<Long> instituicoes = new HashSet<>(cadastroConsulta.codigosInstituicoesPorNomeOuBairro(busca));
        if (instituicoes.isEmpty()) {
            instituicoes = NENHUMA_INSTITUICAO;
        }
        List<Necessidade> necessidades =
                necessidadeRepository.buscarDisponiveis(STATUS_DISPONIVEIS, categoria, padrao, instituicoes);
        return comInstituicao(necessidades);
    }

    @Transactional(readOnly = true)
    public NecessidadeComInstituicao detalharDisponivel(Long codigo) {
        Necessidade necessidade = buscarOuFalhar(codigo);
        if (!necessidade.estaDisponivel()) {
            throw new RecursoNaoEncontradoException("Necessidade não encontrada: " + codigo);
        }
        return comInstituicao(List.of(necessidade)).get(0);
    }

    @Transactional(readOnly = true)
    public MinhasNecessidades listarDaInstituicao(Long codigoInstituicao) {
        List<Necessidade> necessidades = necessidadeRepository.findByCodigoInstituicaoOrderByCodigoDesc(codigoInstituicao);
        long abertas = necessidades.stream().filter(Necessidade::estaDisponivel).count();
        long atendidas = necessidades.stream().filter(n -> n.getStatus() == StatusNecessidade.ATENDIDA).count();
        return new MinhasNecessidades(necessidades, abertas, atendidas);
    }

    private Necessidade buscarOuFalhar(Long codigo) {
        return necessidadeRepository.findById(codigo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Necessidade não encontrada: " + codigo));
    }

    private List<NecessidadeComInstituicao> comInstituicao(List<Necessidade> necessidades) {
        Set<Long> codigos = necessidades.stream().map(Necessidade::getCodigoInstituicao).collect(Collectors.toSet());
        Map<Long, InstituicaoPublica> instituicoes = cadastroConsulta.instituicoesPublicas(codigos);
        return necessidades.stream()
                .map(n -> new NecessidadeComInstituicao(n, instituicoes.get(n.getCodigoInstituicao())))
                .toList();
    }
}
