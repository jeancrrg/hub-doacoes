package com.hubdoacoes.necessidade.service;

import com.hubdoacoes.necessidade.domain.dto.request.RegistrarDoacaoRequest;
import com.hubdoacoes.necessidade.domain.entity.Doacao;
import com.hubdoacoes.necessidade.repository.DoacaoRepository;
import com.hubdoacoes.cadastro.CadastroConsulta;
import com.hubdoacoes.necessidade.domain.entity.Necessidade;
import com.hubdoacoes.necessidade.repository.NecessidadeRepository;
import com.hubdoacoes.shared.exception.AcessoNegadoException;
import com.hubdoacoes.necessidade.domain.mapper.DoacaoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import com.hubdoacoes.shared.exception.RecursoNaoEncontradoException;

@Service
public class DoacaoService {

    private final DoacaoRepository doacaoRepository;
    private final NecessidadeRepository necessidadeRepository;
    private final CadastroConsulta cadastroConsulta;
    private final DoacaoMapper doacaoMapper;

    public DoacaoService(DoacaoRepository doacaoRepository,
                          NecessidadeRepository necessidadeRepository,
                          CadastroConsulta cadastroConsulta,
                          DoacaoMapper doacaoMapper) {
        this.doacaoRepository = doacaoRepository;
        this.necessidadeRepository = necessidadeRepository;
        this.cadastroConsulta = cadastroConsulta;
        this.doacaoMapper = doacaoMapper;
    }

    @Transactional
    public Doacao registrar(Long codigoNecessidade, RegistrarDoacaoRequest request) {
        Necessidade necessidade = necessidadeRepository.findById(codigoNecessidade)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Necessidade não encontrada: " + codigoNecessidade));

        if (!necessidade.getCodigoInstituicao().equals(request.codigoInstituicao())) {
            throw new AcessoNegadoException(
                    "Somente a instituição responsável pela necessidade pode confirmar o recebimento");
        }

        if (!cadastroConsulta.existeDoador(request.codigoDoador())) {
            throw new RecursoNaoEncontradoException("Doador não encontrado: " + request.codigoDoador());
        }

        necessidade.registrarRecebimento(request.quantidade());

        Doacao doacao = doacaoMapper.toEntity(request, codigoNecessidade);
        return doacaoRepository.save(doacao);
    }

    public List<Doacao> listarPorNecessidade(Long codigoNecessidade, Long codigoInstituicao) {
        Necessidade necessidade = necessidadeRepository.findById(codigoNecessidade)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Necessidade não encontrada: " + codigoNecessidade));

        if (!necessidade.getCodigoInstituicao().equals(codigoInstituicao)) {
            throw new AcessoNegadoException(
                    "A instituição informada não é responsável por esta necessidade");
        }

        return doacaoRepository.findByCodigoNecessidadeOrderByDataDoacaoDesc(codigoNecessidade);
    }

    public List<Doacao> listarPorDoador(Long codigoDoador) {
        if (!cadastroConsulta.existeDoador(codigoDoador)) {
            throw new RecursoNaoEncontradoException("Doador não encontrado: " + codigoDoador);
        }
        return doacaoRepository.findByCodigoDoadorOrderByDataDoacaoDesc(codigoDoador);
    }
}
