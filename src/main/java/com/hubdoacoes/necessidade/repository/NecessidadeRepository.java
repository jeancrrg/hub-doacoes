package com.hubdoacoes.necessidade.repository;

import com.hubdoacoes.necessidade.domain.entity.Categoria;
import com.hubdoacoes.necessidade.domain.entity.Necessidade;
import com.hubdoacoes.necessidade.domain.entity.StatusNecessidade;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface NecessidadeRepository extends JpaRepository<Necessidade, Long> {

    List<Necessidade> findByCodigoInstituicaoOrderByCodigoDesc(Long codigoInstituicao);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select n from Necessidade n where n.codigo = :codigo")
    Optional<Necessidade> buscarParaAtualizar(@Param("codigo") Long codigo);

    @Query("""
            select n from Necessidade n
            where n.status in :status
              and (:categoria is null or n.categoria = :categoria)
              and (:padrao is null
                   or lower(n.item) like :padrao escape '!'
                   or n.codigoInstituicao in :instituicoes)
            order by n.codigo desc
            """)
    List<Necessidade> buscarDisponiveis(@Param("status") Collection<StatusNecessidade> status,
                                        @Param("categoria") Categoria categoria,
                                        @Param("padrao") String padrao,
                                        @Param("instituicoes") Collection<Long> instituicoes);
}
