package com.hubdoacoes.cadastro.repository;

import com.hubdoacoes.cadastro.domain.entity.Doador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DoadorRepository extends JpaRepository<Doador, Long> {

    Optional<Doador> findByEmail(String email);

    boolean existsByEmail(String email);
}
