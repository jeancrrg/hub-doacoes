package com.hubdoacoes.necessidade.service;

import com.hubdoacoes.cadastro.CadastroConsulta;
import com.hubdoacoes.necessidade.domain.dto.DoacaoComNomeDoador;
import com.hubdoacoes.necessidade.domain.entity.Doacao;
import com.hubdoacoes.necessidade.domain.entity.Necessidade;
import com.hubdoacoes.necessidade.repository.NecessidadeRepository;
import com.hubdoacoes.shared.exception.AcessoNegadoException;
import com.hubdoacoes.shared.exception.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DoacaoService {

    private final NecessidadeRepository necessidadeRepository;
    private final CadastroConsulta cadastroConsulta;

    public DoacaoService(NecessidadeRepository necessidadeRepository, CadastroConsulta cadastroConsulta) {
        this.necessidadeRepository = necessidadeRepository;
        this.cadastroConsulta = cadastroConsulta;
    }

    @Transactional
    public Doacao registrar(Long codigoNecessidade, int quantidade, Long codigoDoador) {
        Necessidade necessidade = buscarParaAtualizar(codigoNecessidade);
        Doacao doacao = necessidade.registrarDoacao(codigoDoador, quantidade);
        necessidadeRepository.flush();
        return doacao;
    }

    @Transactional
    public Necessidade confirmar(Long codigoNecessidade, Long codigoDoacao, Long codigoInstituicao) {
        Necessidade necessidade = buscarParaAtualizar(codigoNecessidade);
        exigirDona(necessidade, codigoInstituicao);
        necessidade.confirmarDoacao(necessidade.buscarDoacao(codigoDoacao));
        return necessidade;
    }

    @Transactional(readOnly = true)
    public List<DoacaoComNomeDoador> listar(Long codigoNecessidade, Long codigoInstituicao) {
        Necessidade necessidade = necessidadeRepository.findById(codigoNecessidade)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Necessidade não encontrada: " + codigoNecessidade));
        exigirDona(necessidade, codigoInstituicao);
        List<Doacao> doacoes = necessidade.getDoacoes();
        Set<Long> doadores = doacoes.stream().map(Doacao::getCodigoDoador).collect(Collectors.toSet());
        Map<Long, String> nomes = cadastroConsulta.nomesDosDoadores(doadores);
        return doacoes.stream()
                .map(d -> new DoacaoComNomeDoador(d, nomes.get(d.getCodigoDoador())))
                .toList();
    }

    private Necessidade buscarParaAtualizar(Long codigoNecessidade) {
        return necessidadeRepository.buscarParaAtualizar(codigoNecessidade)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Necessidade não encontrada: " + codigoNecessidade));
    }

    private void exigirDona(Necessidade necessidade, Long codigoInstituicao) {
        if (!necessidade.pertenceA(codigoInstituicao)) {
            throw new AcessoNegadoException("Esta necessidade pertence a outra instituição.");
        }
    }
}
