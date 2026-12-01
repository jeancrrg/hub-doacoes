package com.hubdoacoes.necessidade.controller;

import com.hubdoacoes.necessidade.domain.dto.request.RegistrarDoacaoRequest;
import com.hubdoacoes.necessidade.domain.dto.response.DoacaoInstituicaoResponse;
import com.hubdoacoes.necessidade.domain.dto.response.DoacaoResponse;
import com.hubdoacoes.necessidade.domain.dto.response.NecessidadeInstituicaoResponse;
import com.hubdoacoes.necessidade.domain.entity.Doacao;
import com.hubdoacoes.necessidade.domain.mapper.DoacaoMapper;
import com.hubdoacoes.necessidade.domain.mapper.NecessidadeMapper;
import com.hubdoacoes.necessidade.service.DoacaoService;
import com.hubdoacoes.shared.security.UsuarioAutenticado;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/necessidades/{codigoNecessidade}/doacoes")
public class DoacaoController {

    private final DoacaoService doacaoService;
    private final DoacaoMapper doacaoMapper;
    private final NecessidadeMapper necessidadeMapper;

    public DoacaoController(DoacaoService doacaoService, DoacaoMapper doacaoMapper,
                            NecessidadeMapper necessidadeMapper) {
        this.doacaoService = doacaoService;
        this.doacaoMapper = doacaoMapper;
        this.necessidadeMapper = necessidadeMapper;
    }

    @PostMapping
    public ResponseEntity<DoacaoResponse> registrar(@PathVariable Long codigoNecessidade,
                                                    @Valid @RequestBody RegistrarDoacaoRequest request,
                                                    @AuthenticationPrincipal Jwt jwt) {
        Doacao doacao = doacaoService.registrar(codigoNecessidade, request.quantidade(),
                UsuarioAutenticado.de(jwt).codigo());
        return ResponseEntity
                .created(URI.create("/api/necessidades/" + codigoNecessidade + "/doacoes/" + doacao.getCodigo()))
                .body(doacaoMapper.toResponse(doacao));
    }

    @PostMapping("/{codigoDoacao}/confirmar")
    public NecessidadeInstituicaoResponse confirmar(@PathVariable Long codigoNecessidade,
                                                    @PathVariable Long codigoDoacao,
                                                    @AuthenticationPrincipal Jwt jwt) {
        return necessidadeMapper.toInstituicaoResponse(
                doacaoService.confirmar(codigoNecessidade, codigoDoacao, UsuarioAutenticado.de(jwt).codigo()));
    }

    @GetMapping
    public List<DoacaoInstituicaoResponse> listar(@PathVariable Long codigoNecessidade,
                                                  @AuthenticationPrincipal Jwt jwt) {
        return doacaoService.listar(codigoNecessidade, UsuarioAutenticado.de(jwt).codigo()).stream()
                .map(doacaoMapper::toInstituicaoResponse)
                .toList();
    }
}
