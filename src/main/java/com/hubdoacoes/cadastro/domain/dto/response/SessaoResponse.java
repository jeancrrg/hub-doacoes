package com.hubdoacoes.cadastro.domain.dto.response;

import com.hubdoacoes.shared.security.Perfil;

public record SessaoResponse(String token, Perfil perfil, Long codigo, String nome) {
}
