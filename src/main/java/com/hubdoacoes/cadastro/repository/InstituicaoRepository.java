package com.hubdoacoes.cadastro.repository;

import com.hubdoacoes.cadastro.domain.entity.InstituicaoReceptora;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InstituicaoRepository extends JpaRepository<InstituicaoReceptora, Long> {

    Optional<InstituicaoReceptora> findByEmail(String email);

    boolean existsByEmail(String email);
}
