package com.hubdoacoes;

import com.hubdoacoes.cadastro.domain.entity.Doador;
import com.hubdoacoes.cadastro.domain.entity.TipoDoador;
import com.hubdoacoes.cadastro.repository.DoadorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

/** RNF09: dados gravados permanecem após reiniciar a aplicação. */
class PersistenciaTest {

    @TempDir
    Path pasta;

    private ConfigurableApplicationContext subir() {
        return new SpringApplicationBuilder(HubDoacoesApplication.class)
                .web(WebApplicationType.NONE)
                .run("--spring.datasource.url=jdbc:h2:file:" + pasta.resolve("bd"));
    }

    @Test
    void persistenciaSobreviveAoReinicio() {
        Long codigo;
        try (ConfigurableApplicationContext primeira = subir()) {
            codigo = primeira.getBean(DoadorRepository.class)
                    .save(new Doador("Maria", TipoDoador.PESSOA_FISICA, "34999990000", "maria@exemplo.com"))
                    .getCodigo();
        }
        try (ConfigurableApplicationContext segunda = subir()) {
            assertThat(segunda.getBean(DoadorRepository.class).findById(codigo))
                    .isPresent()
                    .get().extracting(Doador::getNome).isEqualTo("Maria");
        }
    }
}
