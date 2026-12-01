package com.hubdoacoes.cadastro.service;

import com.hubdoacoes.cadastro.domain.dto.request.LoginRequest;
import com.hubdoacoes.cadastro.domain.dto.response.SessaoResponse;
import com.hubdoacoes.cadastro.repository.DoadorRepository;
import com.hubdoacoes.cadastro.repository.InstituicaoRepository;
import com.hubdoacoes.shared.exception.CredenciaisInvalidasException;
import com.hubdoacoes.shared.security.JwtService;
import com.hubdoacoes.shared.security.Perfil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final DoadorRepository doadorRepository;
    private final InstituicaoRepository instituicaoRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    private final String hashFalso;

    AuthService(DoadorRepository doadorRepository, InstituicaoRepository instituicaoRepository,
                PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.doadorRepository = doadorRepository;
        this.instituicaoRepository = instituicaoRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.hashFalso = passwordEncoder.encode("senha-inexistente");
    }

    public SessaoResponse autenticar(LoginRequest request) {
        Optional<SessaoResponse> doador = doadorRepository.findByEmail(request.email())
                .filter(d -> passwordEncoder.matches(request.senha(), d.getSenhaHash()))
                .map(d -> new SessaoResponse(jwtService.emitir(d.getCodigo(), Perfil.DOADOR),
                        Perfil.DOADOR, d.getCodigo(), d.getNome()));
        if (doador.isPresent()) {
            return doador.get();
        }
        Optional<SessaoResponse> instituicao = instituicaoRepository.findByEmail(request.email())
                .filter(i -> passwordEncoder.matches(request.senha(), i.getSenhaHash()))
                .map(i -> new SessaoResponse(jwtService.emitir(i.getCodigo(), Perfil.INSTITUICAO),
                        Perfil.INSTITUICAO, i.getCodigo(), i.getNome()));
        if (instituicao.isPresent()) {
            return instituicao.get();
        }
        passwordEncoder.matches(request.senha(), hashFalso);
        throw new CredenciaisInvalidasException();
    }
}
