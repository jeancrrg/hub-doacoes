package com.hubdoacoes.necessidade.service;

import com.hubdoacoes.cadastro.CadastroConsulta;
import com.hubdoacoes.necessidade.domain.dto.request.CadastrarNecessidadeRequest;
import com.hubdoacoes.necessidade.domain.dto.request.EditarNecessidadeRequest;
import com.hubdoacoes.necessidade.domain.entity.Necessidade;
import com.hubdoacoes.necessidade.domain.entity.StatusNecessidade;
import com.hubdoacoes.necessidade.repository.NecessidadeRepository;
import com.hubdoacoes.shared.exception.AcessoNegadoException;
import com.hubdoacoes.necessidade.domain.mapper.NecessidadeMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import com.hubdoacoes.shared.exception.RecursoNaoEncontradoException;

@Service
public class NecessidadeService {

    private static final List<StatusNecessidade> STATUS_DISPONIVEIS =
            List.of(StatusNecessidade.ABERTA, StatusNecessidade.PARCIALMENTE_ATENDIDA);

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
    public Necessidade cadastrar(CadastrarNecessidadeRequest request) {
        if (!cadastroConsulta.existeInstituicao(request.codigoInstituicao())) {
            throw new RecursoNaoEncontradoException("Instituição não encontrada: " + request.codigoInstituicao());
        }
        return necessidadeRepository.save(necessidadeMapper.toEntity(request));
    }

    @Transactional
    public Necessidade editar(Long codigo, EditarNecessidadeRequest request) {
        Necessidade necessidade = buscarOuFalhar(codigo);
        validarPropriedade(necessidade, request.codigoInstituicao());
        necessidade.editar(request.descricao(), request.categoria(), request.quantidadeNecessaria());
        return necessidade;
    }

    @Transactional
    public Necessidade encerrar(Long codigo, Long codigoInstituicao) {
        Necessidade necessidade = buscarOuFalhar(codigo);
        validarPropriedade(necessidade, codigoInstituicao);
        necessidade.encerrar();
        return necessidade;
    }

    public List<Necessidade> listarDisponiveis(String categoria, String busca) {
        List<Necessidade> disponiveis = necessidadeRepository.findByStatusIn(STATUS_DISPONIVEIS);

        return disponiveis.stream()
                .filter(n -> categoria == null || categoria.isBlank() || n.getCategoria().equalsIgnoreCase(categoria))
                .filter(n -> busca == null || busca.isBlank()
                        || n.getDescricao().toLowerCase().contains(busca.toLowerCase())
                        || n.getCategoria().toLowerCase().contains(busca.toLowerCase()))
                .toList();
    }

    public List<Necessidade> listarPorInstituicao(Long codigoInstituicao) {
        return necessidadeRepository.findByCodigoInstituicao(codigoInstituicao);
    }

    public Necessidade buscarOuFalhar(Long codigo) {
        return necessidadeRepository.findById(codigo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Necessidade não encontrada: " + codigo));
    }

    private void validarPropriedade(Necessidade necessidade, Long codigoInstituicao) {
        if (!necessidade.getCodigoInstituicao().equals(codigoInstituicao)) {
            throw new AcessoNegadoException(
                    "Necessidade " + necessidade.getCodigo() + " não pertence à instituição informada");
        }
    }
}
