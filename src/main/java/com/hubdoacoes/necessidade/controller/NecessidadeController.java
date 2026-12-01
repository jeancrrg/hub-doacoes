package com.hubdoacoes.necessidade.controller;

import com.hubdoacoes.necessidade.domain.dto.request.CadastrarNecessidadeRequest;
import com.hubdoacoes.necessidade.domain.dto.response.MinhasNecessidadesResponse;
import com.hubdoacoes.necessidade.domain.dto.response.NecessidadeDetalheResponse;
import com.hubdoacoes.necessidade.domain.dto.response.NecessidadeInstituicaoResponse;
import com.hubdoacoes.necessidade.domain.dto.response.NecessidadePublicaResponse;
import com.hubdoacoes.necessidade.domain.entity.Categoria;
import com.hubdoacoes.necessidade.domain.entity.Necessidade;
import com.hubdoacoes.necessidade.domain.mapper.NecessidadeMapper;
import com.hubdoacoes.necessidade.service.NecessidadeService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
public class NecessidadeController {

    private final NecessidadeService necessidadeService;
    private final NecessidadeMapper necessidadeMapper;

    public NecessidadeController(NecessidadeService necessidadeService, NecessidadeMapper necessidadeMapper) {
        this.necessidadeService = necessidadeService;
        this.necessidadeMapper = necessidadeMapper;
    }

    @GetMapping("/necessidades")
    public List<NecessidadePublicaResponse> listarDisponiveis(
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) Categoria categoria) {
        return necessidadeService.listarDisponiveis(busca, categoria).stream()
                .map(necessidadeMapper::toPublicaResponse)
                .toList();
    }

    @GetMapping("/necessidades/{codigo}")
    public NecessidadeDetalheResponse detalhar(@PathVariable Long codigo) {
        return necessidadeMapper.toDetalheResponse(necessidadeService.detalharDisponivel(codigo));
    }

    @PostMapping("/necessidades")
    public ResponseEntity<NecessidadeInstituicaoResponse> cadastrar(
            @Valid @RequestBody CadastrarNecessidadeRequest request, @AuthenticationPrincipal Jwt jwt) {
        Necessidade necessidade = necessidadeService.cadastrar(request, UsuarioAutenticado.de(jwt).codigo());
        return ResponseEntity.created(URI.create("/api/necessidades/" + necessidade.getCodigo()))
                .body(necessidadeMapper.toInstituicaoResponse(necessidade));
    }

    @PostMapping("/necessidades/{codigo}/encerrar")
    public NecessidadeInstituicaoResponse encerrar(@PathVariable Long codigo, @AuthenticationPrincipal Jwt jwt) {
        Necessidade necessidade = necessidadeService.encerrar(codigo, UsuarioAutenticado.de(jwt).codigo());
        return necessidadeMapper.toInstituicaoResponse(necessidade);
    }

    @GetMapping("/instituicoes/me/necessidades")
    public MinhasNecessidadesResponse minhas(@AuthenticationPrincipal Jwt jwt) {
        return necessidadeMapper.toMinhasResponse(
                necessidadeService.listarDaInstituicao(UsuarioAutenticado.de(jwt).codigo()));
    }
}
