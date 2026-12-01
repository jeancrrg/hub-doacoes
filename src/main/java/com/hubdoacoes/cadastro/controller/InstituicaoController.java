package com.hubdoacoes.cadastro.controller;

import com.hubdoacoes.cadastro.domain.dto.request.CadastrarInstituicaoRequest;
import com.hubdoacoes.cadastro.domain.dto.response.InstituicaoResponse;
import com.hubdoacoes.cadastro.domain.entity.InstituicaoReceptora;
import com.hubdoacoes.cadastro.domain.mapper.InstituicaoMapper;
import com.hubdoacoes.cadastro.service.InstituicaoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/instituicoes")
public class InstituicaoController {

    private final InstituicaoService instituicaoService;
    private final InstituicaoMapper instituicaoMapper;

    public InstituicaoController(InstituicaoService instituicaoService, InstituicaoMapper instituicaoMapper) {
        this.instituicaoService = instituicaoService;
        this.instituicaoMapper = instituicaoMapper;
    }

    @PostMapping
    public ResponseEntity<InstituicaoResponse> cadastrar(@Valid @RequestBody CadastrarInstituicaoRequest request) {
        InstituicaoReceptora instituicao = instituicaoService.cadastrar(request);
        return ResponseEntity.created(URI.create("/api/instituicoes/" + instituicao.getCodigo()))
                .body(instituicaoMapper.toResponse(instituicao));
    }
}
