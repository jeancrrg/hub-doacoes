package com.hubdoacoes.cadastro;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Base64;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper json;
    @Autowired JwtDecoder jwtDecoder;

    private String cadastrarDoador(String email) throws Exception {
        mockMvc.perform(post("/api/doadores").contentType(MediaType.APPLICATION_JSON).content("""
                {"nome":"Joana","tipo":"PESSOA_FISICA","telefone":"34999990000","email":"%s","senha":"senha12345"}
                """.formatted(email))).andExpect(status().isCreated());
        return email;
    }

    private void cadastrarInstituicao(String email) throws Exception {
        mockMvc.perform(post("/api/instituicoes").contentType(MediaType.APPLICATION_JSON).content("""
                {"nome":"Abrigo Luz","telefone":"3433334444","email":"%s","senha":"senha12345",
                 "endereco":{"logradouro":"Rua B","numero":"20","bairro":"Martins","cidade":"Uberlândia","siglaEstado":"MG"},
                 "orientacoesRecebimento":"Itens limpos","horariosRecebimento":"Seg a sex"}
                """.formatted(email))).andExpect(status().isCreated());
    }

    private MvcResult login(String email, String senha) throws Exception {
        return mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"%s\",\"senha\":\"%s\"}".formatted(email, senha))).andReturn();
    }

    @Test
    void loginDoadorValido_retornaTokenEPerfilDOADOR() throws Exception {
        String email = cadastrarDoador(UUID.randomUUID() + "@exemplo.com");
        MvcResult r = login(email, "senha12345");
        assertThat(r.getResponse().getStatus()).isEqualTo(200);
        JsonNode corpo = json.readTree(r.getResponse().getContentAsString());
        assertThat(corpo.get("perfil").asText()).isEqualTo("DOADOR");
        assertThat(corpo.get("nome").asText()).isEqualTo("Joana");
        assertThat(corpo.get("token").asText()).isNotBlank();
        var jwt = jwtDecoder.decode(corpo.get("token").asText());
        assertThat(jwt.getSubject()).isEqualTo(corpo.get("codigo").asText());
        assertThat(jwt.getClaimAsString("perfil")).isEqualTo("DOADOR");
    }

    @Test
    void loginInstituicaoValido_retornaPerfilINSTITUICAO() throws Exception {
        String email = UUID.randomUUID() + "@exemplo.com";
        cadastrarInstituicao(email);
        JsonNode corpo = json.readTree(login(email.toUpperCase(), "senha12345").getResponse().getContentAsString());
        assertThat(corpo.get("perfil").asText()).isEqualTo("INSTITUICAO");
    }

    @Test
    void senhaErrada_e_emailInexistente_retornamMesmaMensagemGenerica401() throws Exception {
        String email = cadastrarDoador(UUID.randomUUID() + "@exemplo.com");
        MvcResult senhaErrada = login(email, "outra-senha-errada");
        MvcResult emailInexistente = login(UUID.randomUUID() + "@exemplo.com", "senha12345");
        assertThat(senhaErrada.getResponse().getStatus()).isEqualTo(401);
        assertThat(emailInexistente.getResponse().getStatus()).isEqualTo(401);
        assertThat(senhaErrada.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8))
                .isEqualTo(emailInexistente.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8))
                .contains("E-mail ou senha inválidos.");
    }

    @Test
    void tokenNaoContemSenha() throws Exception {
        String email = cadastrarDoador(UUID.randomUUID() + "@exemplo.com");
        JsonNode corpo = json.readTree(login(email, "senha12345").getResponse().getContentAsString());
        String payload = new String(Base64.getUrlDecoder().decode(corpo.get("token").asText().split("\\.")[1]));
        assertThat(payload).doesNotContain("senha").doesNotContain("senha12345").doesNotContain("email");
    }

    @Test
    void semToken_emRotaPrivada_retorna401() throws Exception {
        mockMvc.perform(get("/api/doadores/1/doacoes")).andExpect(status().isUnauthorized());
    }

    @Test
    void comTokenValido_passaPelaAutenticacao() throws Exception {
        String email = cadastrarDoador(UUID.randomUUID() + "@exemplo.com");
        String token = json.readTree(login(email, "senha12345").getResponse().getContentAsString()).get("token").asText();
        int status = mockMvc.perform(get("/api/doadores/999999/doacoes").header("Authorization", "Bearer " + token))
                .andReturn().getResponse().getStatus();
        assertThat(status).isNotIn(401, 403);
    }

    @Test
    void tokenInvalido_retorna401() throws Exception {
        mockMvc.perform(get("/api/doadores/1/doacoes").header("Authorization", "Bearer token.invalido.aqui"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rotaDeCampanhas_ehNegada() throws Exception {
        String email = cadastrarDoador(UUID.randomUUID() + "@exemplo.com");
        String token = json.readTree(login(email, "senha12345").getResponse().getContentAsString()).get("token").asText();
        mockMvc.perform(get("/api/campanhas/1").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/campanhas").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }
}
