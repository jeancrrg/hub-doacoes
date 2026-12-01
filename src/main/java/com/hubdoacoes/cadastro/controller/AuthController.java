package com.hubdoacoes.cadastro.controller;

import com.hubdoacoes.cadastro.domain.dto.request.LoginRequest;
import com.hubdoacoes.cadastro.domain.dto.response.SessaoResponse;
import com.hubdoacoes.cadastro.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public SessaoResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.autenticar(request);
    }
}
