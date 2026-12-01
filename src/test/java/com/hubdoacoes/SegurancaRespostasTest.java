package com.hubdoacoes;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SegurancaRespostasTest {

    private static final String SENHA = "SenhaSecreta#987";

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper json;

    private final List<String> respostas = new ArrayList<>();

    private String corpoDe(MockHttpServletRequestBuilder requisicao) throws Exception {
        String corpo = mockMvc.perform(requisicao).andReturn().getResponse().getContentAsString();
        respostas.add(corpo);
        return corpo;
    }

    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder requisicao, String conteudo) {
        return requisicao.contentType(MediaType.APPLICATION_JSON).content(conteudo);
    }

    private String token(String email) throws Exception {
        String sessao = corpoDe(json(post("/api/auth/login"),
                "{\"email\":\"%s\",\"senha\":\"%s\"}".formatted(email, SENHA)));
        return json.readTree(sessao).get("token").asText();
    }

    @Test
    void senhaNuncaApareceEmNenhumaResposta() throws Exception {
        String sufixo = UUID.randomUUID().toString().replace("-", "");
        String emailInstituicao = "inst" + sufixo + "@exemplo.com";
        String emailDoador = "doador" + sufixo + "@exemplo.com";

        corpoDe(json(post("/api/instituicoes"), """
                {"nome":"Casa %s","telefone":"3433334444","email":"%s","senha":"%s",
                 "endereco":{"logradouro":"Rua A","numero":"10","bairro":"Centro","cidade":"Uberlândia","siglaEstado":"MG"},
                 "orientacoesRecebimento":"Itens limpos","horariosRecebimento":"Seg a sex"}
                """.formatted(sufixo, emailInstituicao, SENHA)));
        corpoDe(json(post("/api/doadores"), """
                {"nome":"Doador %s","tipo":"PESSOA_FISICA","telefone":"34999990000","email":"%s","senha":"%s"}
                """.formatted(sufixo, emailDoador, SENHA)));

        String tokenInstituicao = token(emailInstituicao);
        String tokenDoador = token(emailDoador);
        corpoDe(json(post("/api/auth/login"), "{\"email\":\"%s\",\"senha\":\"errada\"}".formatted(emailDoador)));

        String criada = corpoDe(json(post("/api/necessidades").header("Authorization", "Bearer " + tokenInstituicao), """
                {"item":"Item %s","descricao":"Descrição","categoria":"ALIMENTOS","quantidadeNecessaria":10,"unidade":"KG"}
                """.formatted(sufixo)));
        long necessidade = json.readTree(criada).get("codigo").asLong();

        corpoDe(get("/api/necessidades?busca=" + sufixo));
        corpoDe(get("/api/necessidades/" + necessidade));
        String doacao = corpoDe(json(post("/api/necessidades/" + necessidade + "/doacoes")
                .header("Authorization", "Bearer " + tokenDoador), "{\"quantidade\":4}"));
        long codigoDoacao = json.readTree(doacao).get("codigo").asLong();
        corpoDe(post("/api/necessidades/" + necessidade + "/doacoes/" + codigoDoacao + "/confirmar")
                .header("Authorization", "Bearer " + tokenInstituicao));
        corpoDe(get("/api/necessidades/" + necessidade + "/doacoes").header("Authorization", "Bearer " + tokenInstituicao));
        corpoDe(get("/api/instituicoes/me/necessidades").header("Authorization", "Bearer " + tokenInstituicao));

        assertThat(respostas).isNotEmpty().allSatisfy(corpo -> {
            assertThat(corpo).doesNotContain(SENHA);
            assertThat(corpo).doesNotContain("senhaHash");
            assertThat(corpo).doesNotContain("$2a$");
            assertThat(corpo).doesNotContain("$2b$");
        });
    }
}
