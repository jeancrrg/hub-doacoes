package com.hubdoacoes.shared.security;

import org.springframework.security.oauth2.jwt.Jwt;

public record UsuarioAutenticado(Long codigo, Perfil perfil) {

    public static UsuarioAutenticado de(Jwt jwt) {
        return new UsuarioAutenticado(Long.valueOf(jwt.getSubject()), Perfil.valueOf(jwt.getClaimAsString("perfil")));
    }
}
