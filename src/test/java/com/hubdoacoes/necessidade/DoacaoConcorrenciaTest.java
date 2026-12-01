package com.hubdoacoes.necessidade;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hubdoacoes.apoio.Contas;
import com.hubdoacoes.apoio.Contas.Conta;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DoacaoConcorrenciaTest {

    private static final int DOACOES = 20;
    private static final int QUANTIDADE_POR_DOACAO = 5;

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper json;

    @Test
    void confirmacoesSimultaneas_naoPerdemIncremento_restanteNuncaNegativo() throws Exception {
        Contas contas = new Contas(mockMvc, json);
        Conta instituicao = contas.instituicao("Casa Concorrência", "Centro");
        Conta doador = contas.doador("Doador Concorrência");

        String corpo = """
                {"item":"Concorrencia","descricao":"Teste","categoria":"ALIMENTOS","quantidadeNecessaria":%d,"unidade":"KG"}
                """.formatted(DOACOES * QUANTIDADE_POR_DOACAO);
        String criada = mockMvc.perform(post("/api/necessidades").header("Authorization", instituicao.bearer())
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andReturn().getResponse().getContentAsString();
        long necessidade = json.readTree(criada).get("codigo").asLong();

        List<Long> doacoes = new ArrayList<>();
        for (int i = 0; i < DOACOES; i++) {
            String resposta = mockMvc.perform(post("/api/necessidades/" + necessidade + "/doacoes")
                            .header("Authorization", doador.bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"quantidade\":" + QUANTIDADE_POR_DOACAO + "}"))
                    .andExpect(status().isCreated())
                    .andReturn().getResponse().getContentAsString();
            doacoes.add(json.readTree(resposta).get("codigo").asLong());
        }

        ExecutorService pool = Executors.newFixedThreadPool(DOACOES);
        List<Future<Integer>> resultados = new ArrayList<>();
        for (Long doacao : doacoes) {
            Callable<Integer> confirmacao = () -> mockMvc.perform(
                            post("/api/necessidades/" + necessidade + "/doacoes/" + doacao + "/confirmar")
                                    .header("Authorization", instituicao.bearer()))
                    .andReturn().getResponse().getStatus();
            resultados.add(pool.submit(confirmacao));
        }
        for (Future<Integer> resultado : resultados) {
            assertThat(resultado.get()).isEqualTo(200);
        }
        pool.shutdown();

        mockMvc.perform(get("/api/instituicoes/me/necessidades").header("Authorization", instituicao.bearer()))
                .andExpect(jsonPath("$.necessidades[0].quantidadeAtendida").value(DOACOES * QUANTIDADE_POR_DOACAO))
                .andExpect(jsonPath("$.necessidades[0].quantidadeRestante").value(0))
                .andExpect(jsonPath("$.necessidades[0].status").value("ATENDIDA"));
    }
}
