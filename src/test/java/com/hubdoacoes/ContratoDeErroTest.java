package com.hubdoacoes;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(ContratoDeErroTest.ControllerQueFalha.class)
class ContratoDeErroTest {

    @RestController
    @TestConfiguration
    static class ControllerQueFalha {
        @GetMapping("/teste/falha")
        String falha() {
            throw new IllegalStateException("detalhe-interno-secreto");
        }
    }

    @Autowired
    MockMvc mockMvc;

    @Test
    void variosCamposInvalidos_listamTodosOsCampos() throws Exception {
        mockMvc.perform(post("/api/doadores").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\",\"tipo\":\"PESSOA_FISICA\",\"telefone\":\"\",\"email\":\"invalido\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erros[*].campo", containsInAnyOrder("nome", "telefone", "email", "senha")));
    }

    @Test
    void jsonMalformado_retorna400Generico() throws Exception {
        mockMvc.perform(post("/api/doadores").contentType(MediaType.APPLICATION_JSON).content("{nao-e-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser
    void erroInterno_naoVazaDetalhes() throws Exception {
        mockMvc.perform(get("/teste/falha"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(content().string(not(containsString("detalhe-interno-secreto"))));
    }
}
