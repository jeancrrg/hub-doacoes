package com.hubdoacoes.campanha.repository;

import com.hubdoacoes.campanha.domain.entity.Campanha;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CampanhaRepository extends JpaRepository<Campanha, Long> {
}
