package com.hubdoacoes.cadastro.controller;

import com.hubdoacoes.cadastro.domain.dto.request.CadastrarDoadorRequest;
import com.hubdoacoes.cadastro.domain.dto.response.DoadorResponse;
import com.hubdoacoes.cadastro.domain.entity.Doador;
import com.hubdoacoes.cadastro.domain.mapper.DoadorMapper;
import com.hubdoacoes.cadastro.service.DoadorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/doadores")
public class DoadorController {

    private final DoadorService doadorService;
    private final DoadorMapper doadorMapper;

    public DoadorController(DoadorService doadorService, DoadorMapper doadorMapper) {
        this.doadorService = doadorService;
        this.doadorMapper = doadorMapper;
    }

    @PostMapping
    public ResponseEntity<DoadorResponse> cadastrar(@Valid @RequestBody CadastrarDoadorRequest request) {
        Doador doador = doadorService.cadastrar(request);
        return ResponseEntity.created(URI.create("/api/doadores/" + doador.getCodigo()))
                .body(doadorMapper.toResponse(doador));
    }
}
