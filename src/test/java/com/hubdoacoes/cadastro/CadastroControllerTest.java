package com.hubdoacoes.cadastro;

import com.hubdoacoes.cadastro.repository.DoadorRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CadastroControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired DoadorRepository doadorRepository;
    @Autowired PasswordEncoder passwordEncoder;

    static String email() {
        return UUID.randomUUID() + "@exemplo.com";
    }

    static String doadorJson(String email, String tipo, String senha) {
        return """
                {"nome":"Maria Souza","tipo":"%s","telefone":"34999990000","email":"%s","senha":"%s"}
                """.formatted(tipo, email, senha);
    }

    static String instituicaoJson(String email, String bairro) {
        return """
                {"nome":"Casa Esperança","telefone":"3433334444","email":"%s","senha":"senha12345",
                 "endereco":{"logradouro":"Rua A","numero":"10","bairro":"%s","cidade":"Uberlândia","siglaEstado":"MG"},
                 "orientacoesRecebimento":"Itens limpos e em bom estado","horariosRecebimento":"Seg a sex, 9h às 17h"}
                """.formatted(email, bairro);
    }

    ResultActions cadastrarDoador(String json) throws Exception {
        return mockMvc.perform(post("/api/doadores").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    ResultActions cadastrarInstituicao(String json) throws Exception {
        return mockMvc.perform(post("/api/instituicoes").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void cadastraDoador_retorna201SemDadosPessoaisNemSenhaNaResposta() throws Exception {
        cadastrarDoador(doadorJson(email(), "EMPRESA", "senha12345"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").isNumber())
                .andExpect(jsonPath("$.nome").value("Maria Souza"))
                .andExpect(jsonPath("$.tipo").value("EMPRESA"))
                .andExpect(jsonPath("$.senha").doesNotExist())
                .andExpect(jsonPath("$.senhaHash").doesNotExist())
                .andExpect(jsonPath("$.email").doesNotExist())
                .andExpect(jsonPath("$.telefone").doesNotExist());
    }

    @Test
    void tipoInvalido_retorna400ComCampoTipo() throws Exception {
        cadastrarDoador(doadorJson(email(), "ALIEN", "senha12345"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[*].campo", contains("tipo")));
    }

    @Test
    void senhaMenorQue8_retorna400ComCampoSenha() throws Exception {
        cadastrarDoador(doadorJson(email(), "PESSOA_FISICA", "curta"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[*].campo", contains("senha")));
    }

    @Test
    void emailDuplicado_retorna409_inclusiveEntreDoadorEInstituicao() throws Exception {
        String email = email();
        cadastrarDoador(doadorJson(email, "PESSOA_FISICA", "senha12345")).andExpect(status().isCreated());
        cadastrarDoador(doadorJson(email, "PESSOA_FISICA", "senha12345")).andExpect(status().isConflict());
        cadastrarInstituicao(instituicaoJson(email, "Centro")).andExpect(status().isConflict());
    }

    @Test
    void emailEhNormalizado_maiusculasEEspacos() throws Exception {
        String email = email();
        cadastrarDoador(doadorJson(email, "PESSOA_FISICA", "senha12345")).andExpect(status().isCreated());
        cadastrarDoador(doadorJson("  " + email.toUpperCase() + " ", "PESSOA_FISICA", "senha12345"))
                .andExpect(status().isConflict());
    }

    @Test
    void senhaPersistidaComoHashBCrypt() throws Exception {
        String email = email();
        cadastrarDoador(doadorJson(email, "PESSOA_FISICA", "senha12345")).andExpect(status().isCreated());
        var doador = doadorRepository.findByEmail(email).orElseThrow();
        assertThat(doador.getSenhaHash()).isNotEqualTo("senha12345").startsWith("$2");
        assertThat(passwordEncoder.matches("senha12345", doador.getSenhaHash())).isTrue();
    }

    @Test
    void cadastraInstituicaoCompleta_retorna201SoComCodigoENome() throws Exception {
        cadastrarInstituicao(instituicaoJson(email(), "Santa Mônica"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").isNumber())
                .andExpect(jsonPath("$.nome").value("Casa Esperança"))
                .andExpect(jsonPath("$.email").doesNotExist())
                .andExpect(jsonPath("$.senhaHash").doesNotExist());
    }

    @Test
    void instituicaoSemBairro_retorna400ComCampoEnderecoBairro() throws Exception {
        cadastrarInstituicao(instituicaoJson(email(), ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[*].campo", contains("endereco.bairro")))
                .andExpect(jsonPath("$.erros[*].mensagem", not(contains(""))));
    }
}
