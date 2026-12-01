package com.hubdoacoes.cadastro.repository;

import com.hubdoacoes.cadastro.domain.entity.Doador;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoadorRepository extends JpaRepository<Doador, Long> {
}
