package com.hubdoacoes.necessidade.repository;

import com.hubdoacoes.necessidade.domain.entity.Necessidade;
import com.hubdoacoes.necessidade.domain.entity.StatusNecessidade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NecessidadeRepository extends JpaRepository<Necessidade, Long> {

    List<Necessidade> findByStatusIn(List<StatusNecessidade> status);

    List<Necessidade> findByCodigoInstituicao(Long codigoInstituicao);
}
