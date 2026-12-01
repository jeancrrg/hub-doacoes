package com.hubdoacoes.cadastro.repository;

import com.hubdoacoes.cadastro.domain.entity.InstituicaoReceptora;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InstituicaoRepository extends JpaRepository<InstituicaoReceptora, Long> {

    Optional<InstituicaoReceptora> findByEmail(String email);

    boolean existsByEmail(String email);

    @Query("""
            select i.codigo from InstituicaoReceptora i
            where lower(i.nome) like :padrao escape '!'
               or lower(i.endereco.bairro) like :padrao escape '!'
            """)
    List<Long> findCodigosPorNomeOuBairro(@Param("padrao") String padrao);
}
