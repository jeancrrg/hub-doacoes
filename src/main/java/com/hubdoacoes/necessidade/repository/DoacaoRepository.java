package com.hubdoacoes.necessidade.repository;

import com.hubdoacoes.necessidade.domain.entity.Doacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DoacaoRepository extends JpaRepository<Doacao, Long> {

    List<Doacao> findByCodigoNecessidadeOrderByDataDoacaoDesc(Long codigoNecessidade);

    List<Doacao> findByCodigoDoadorOrderByDataDoacaoDesc(Long codigoDoador);
}
