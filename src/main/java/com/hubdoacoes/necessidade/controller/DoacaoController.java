package com.hubdoacoes.necessidade.controller;

import com.hubdoacoes.necessidade.domain.dto.response.DoacaoResponse;
import com.hubdoacoes.necessidade.domain.mapper.DoacaoMapper;
import com.hubdoacoes.necessidade.domain.dto.request.RegistrarDoacaoRequest;
import com.hubdoacoes.necessidade.domain.entity.Doacao;
import com.hubdoacoes.necessidade.service.DoacaoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
public class DoacaoController {

    private final DoacaoService doacaoService;
    private final DoacaoMapper doacaoMapper;

    public DoacaoController(DoacaoService doacaoService, DoacaoMapper doacaoMapper) {
        this.doacaoService = doacaoService;
        this.doacaoMapper = doacaoMapper;
    }

    @PostMapping("/api/necessidades/{codigoNecessidade}/doacoes")
    public ResponseEntity<DoacaoResponse> registrar(@PathVariable Long codigoNecessidade,
                                                      @Valid @RequestBody RegistrarDoacaoRequest request) {
        Doacao doacao = doacaoService.registrar(codigoNecessidade, request);
        return ResponseEntity.created(URI.create("/api/doacoes/" + doacao.getCodigo()))
                .body(doacaoMapper.toResponse(doacao));
    }

    @GetMapping("/api/necessidades/{codigoNecessidade}/doacoes")
    public List<DoacaoResponse> listarPorNecessidade(@PathVariable Long codigoNecessidade,
                                                       @RequestParam Long codigoInstituicao) {
        return doacaoService.listarPorNecessidade(codigoNecessidade, codigoInstituicao).stream()
                .map(doacaoMapper::toResponse)
                .toList();
    }

    @GetMapping("/api/doadores/{codigoDoador}/doacoes")
    public List<DoacaoResponse> listarPorDoador(@PathVariable Long codigoDoador) {
        return doacaoService.listarPorDoador(codigoDoador).stream()
                .map(doacaoMapper::toResponse)
                .toList();
    }
}
