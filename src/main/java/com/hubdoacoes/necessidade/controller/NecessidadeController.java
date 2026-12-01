package com.hubdoacoes.necessidade.controller;

import com.hubdoacoes.necessidade.domain.dto.request.CadastrarNecessidadeRequest;
import com.hubdoacoes.necessidade.domain.dto.request.EditarNecessidadeRequest;
import com.hubdoacoes.necessidade.domain.dto.request.EncerrarNecessidadeRequest;
import com.hubdoacoes.necessidade.domain.dto.response.NecessidadeResponse;
import com.hubdoacoes.necessidade.domain.mapper.NecessidadeMapper;
import com.hubdoacoes.necessidade.domain.entity.Necessidade;
import com.hubdoacoes.necessidade.service.NecessidadeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/necessidades")
public class NecessidadeController {

    private final NecessidadeService necessidadeService;
    private final NecessidadeMapper necessidadeMapper;

    public NecessidadeController(NecessidadeService necessidadeService, NecessidadeMapper necessidadeMapper) {
        this.necessidadeService = necessidadeService;
        this.necessidadeMapper = necessidadeMapper;
    }

    @PostMapping
    public ResponseEntity<NecessidadeResponse> cadastrar(@Valid @RequestBody CadastrarNecessidadeRequest request) {
        Necessidade necessidade = necessidadeService.cadastrar(request);
        return ResponseEntity.created(URI.create("/api/necessidades/" + necessidade.getCodigo()))
                .body(necessidadeMapper.toResponse(necessidade));
    }

    @GetMapping
    public List<NecessidadeResponse> listarDisponiveis(
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String busca) {
        return necessidadeService.listarDisponiveis(categoria, busca).stream()
                .map(necessidadeMapper::toResponse)
                .toList();
    }

    @GetMapping("/{codigo}")
    public NecessidadeResponse buscar(@PathVariable Long codigo) {
        return necessidadeMapper.toResponse(necessidadeService.buscarOuFalhar(codigo));
    }

    @PutMapping("/{codigo}")
    public NecessidadeResponse editar(@PathVariable Long codigo, @Valid @RequestBody EditarNecessidadeRequest request) {
        return necessidadeMapper.toResponse(necessidadeService.editar(codigo, request));
    }

    @PostMapping("/{codigo}/encerrar")
    public NecessidadeResponse encerrar(@PathVariable Long codigo, @Valid @RequestBody EncerrarNecessidadeRequest request) {
        return necessidadeMapper.toResponse(necessidadeService.encerrar(codigo, request.codigoInstituicao()));
    }
}
