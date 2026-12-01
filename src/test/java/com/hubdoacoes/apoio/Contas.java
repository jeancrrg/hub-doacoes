package com.hubdoacoes.apoio;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

public class Contas {

    public record Conta(Long codigo, String token, String nome, String email) {
        public String bearer() {
            return "Bearer " + token;
        }
    }

    private final MockMvc mockMvc;
    private final ObjectMapper json;

    public Contas(MockMvc mockMvc, ObjectMapper json) {
        this.mockMvc = mockMvc;
        this.json = json;
    }

    public Conta instituicao(String nome, String bairro) throws Exception {
        String email = UUID.randomUUID() + "@instituicao.com";
        mockMvc.perform(post("/api/instituicoes").contentType(MediaType.APPLICATION_JSON).content("""
                {"nome":"%s","telefone":"3433334444","email":"%s","senha":"senha12345",
                 "endereco":{"logradouro":"Rua A","numero":"10","bairro":"%s","cidade":"Uberlândia","siglaEstado":"MG"},
                 "orientacoesRecebimento":"Itens limpos e em bom estado","horariosRecebimento":"Seg a sex, 9h às 17h"}
                """.formatted(nome, email, bairro)));
        return entrar(email);
    }

    public Conta doador(String nome) throws Exception {
        String email = UUID.randomUUID() + "@doador.com";
        mockMvc.perform(post("/api/doadores").contentType(MediaType.APPLICATION_JSON).content("""
                {"nome":"%s","tipo":"PESSOA_FISICA","telefone":"34999990000","email":"%s","senha":"senha12345"}
                """.formatted(nome, email)));
        return entrar(email);
    }

    private Conta entrar(String email) throws Exception {
        String corpo = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"%s\",\"senha\":\"senha12345\"}".formatted(email)))
                .andReturn().getResponse().getContentAsString();
        JsonNode sessao = json.readTree(corpo);
        return new Conta(sessao.get("codigo").asLong(), sessao.get("token").asText(), sessao.get("nome").asText(), email);
    }
}
