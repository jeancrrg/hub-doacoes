package com.hubdoacoes.cadastro.repository;

import com.hubdoacoes.cadastro.domain.entity.InstituicaoReceptora;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InstituicaoRepository extends JpaRepository<InstituicaoReceptora, Long> {
}
