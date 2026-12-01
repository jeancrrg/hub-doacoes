package com.hubdoacoes.campanha.controller;

import com.hubdoacoes.campanha.domain.dto.response.CampanhaResponse;
import com.hubdoacoes.campanha.domain.mapper.CampanhaMapper;
import com.hubdoacoes.campanha.domain.dto.request.PublicarCampanhaRequest;
import com.hubdoacoes.campanha.domain.entity.Campanha;
import com.hubdoacoes.campanha.service.CampanhaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/campanhas")
public class CampanhaController {

    private final CampanhaService campanhaService;
    private final CampanhaMapper campanhaMapper;

    public CampanhaController(CampanhaService campanhaService, CampanhaMapper campanhaMapper) {
        this.campanhaService = campanhaService;
        this.campanhaMapper = campanhaMapper;
    }

    @PostMapping
    public ResponseEntity<CampanhaResponse> publicar(@Valid @RequestBody PublicarCampanhaRequest request) {
        Campanha campanha = campanhaService.publicar(request);
        CampanhaResponse response = campanhaMapper.toResponse(campanha);
        return ResponseEntity.created(URI.create("/api/campanhas/" + campanha.getCodigo())).body(response);
    }
}
