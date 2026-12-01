package com.hubdoacoes.necessidade;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hubdoacoes.apoio.Contas;
import com.hubdoacoes.apoio.Contas.Conta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DoacaoControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper json;

    Contas contas;
    Conta instituicao;
    Conta doador;
    String marca;

    @BeforeEach
    void preparar() throws Exception {
        contas = new Contas(mockMvc, json);
        marca = "doacao" + UUID.randomUUID().toString().replace("-", "");
        instituicao = contas.instituicao("Casa " + marca, "Centro");
        doador = contas.doador("Joana Doadora");
    }

    long novaNecessidade(Conta dona, int quantidade) throws Exception {
        String corpo = """
                {"item":"%s","descricao":"Descrição","categoria":"ALIMENTOS","quantidadeNecessaria":%d,"unidade":"KG"}
                """.formatted(marca, quantidade);
        String resposta = mockMvc.perform(post("/api/necessidades").header("Authorization", dona.bearer())
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return json.readTree(resposta).get("codigo").asLong();
    }

    ResultActions doar(Conta quem, long necessidade, int quantidade) throws Exception {
        var requisicao = post("/api/necessidades/" + necessidade + "/doacoes")
                .contentType(MediaType.APPLICATION_JSON).content("{\"quantidade\":" + quantidade + "}");
        return mockMvc.perform(quem == null ? requisicao : requisicao.header("Authorization", quem.bearer()));
    }

    long doarEObterCodigo(Conta quem, long necessidade, int quantidade) throws Exception {
        String resposta = doar(quem, necessidade, quantidade).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(resposta).get("codigo").asLong();
    }

    ResultActions confirmar(Conta quem, long necessidade, long doacao) throws Exception {
        return mockMvc.perform(post("/api/necessidades/" + necessidade + "/doacoes/" + doacao + "/confirmar")
                .header("Authorization", quem.bearer()));
    }

    ResultActions historico(Conta quem, long necessidade) throws Exception {
        return mockMvc.perform(get("/api/necessidades/" + necessidade + "/doacoes")
                .header("Authorization", quem.bearer()));
    }

    ResultActions minhas() throws Exception {
        return mockMvc.perform(get("/api/instituicoes/me/necessidades").header("Authorization", instituicao.bearer()));
    }

    @Test
    void doadorDoaParaNecessidadeDisponivel_retorna201Pendente() throws Exception {
        long necessidade = novaNecessidade(instituicao, 10);
        doar(doador, necessidade, 4)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").isNumber())
                .andExpect(jsonPath("$.quantidadeDoada").value(4))
                .andExpect(jsonPath("$.status").value("PENDENTE"));
    }

    @Test
    void doacaoPendente_naoAlteraQuantidadesDaNecessidade() throws Exception {
        long necessidade = novaNecessidade(instituicao, 10);
        doar(doador, necessidade, 4).andExpect(status().isCreated());
        mockMvc.perform(get("/api/necessidades/" + necessidade))
                .andExpect(jsonPath("$.quantidadeAtendida").value(0))
                .andExpect(jsonPath("$.quantidadeRestante").value(10))
                .andExpect(jsonPath("$.status").value("ABERTA"));
    }

    @Test
    void semToken_ouInstituicaoDoando_retorna401Ou403() throws Exception {
        long necessidade = novaNecessidade(instituicao, 10);
        doar(null, necessidade, 1).andExpect(status().isUnauthorized());
        doar(instituicao, necessidade, 1).andExpect(status().isForbidden());
    }

    @Test
    void quantidadeZeroOuNegativa_retorna400ComCampoQuantidade() throws Exception {
        long necessidade = novaNecessidade(instituicao, 10);
        doar(doador, necessidade, 0).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[*].campo", contains("quantidade")));
        doar(doador, necessidade, -3).andExpect(status().isBadRequest());
    }

    @Test
    void doarParaNecessidadeInexistente_retorna404() throws Exception {
        doar(doador, 99999999L, 1).andExpect(status().isNotFound());
    }

    @Test
    void doarParaNecessidadeEncerrada_retorna409() throws Exception {
        long necessidade = novaNecessidade(instituicao, 10);
        mockMvc.perform(post("/api/necessidades/" + necessidade + "/encerrar").header("Authorization", instituicao.bearer()));
        doar(doador, necessidade, 1).andExpect(status().isConflict());
    }

    @Test
    void doadorConfirmando_retorna403() throws Exception {
        long necessidade = novaNecessidade(instituicao, 10);
        long doacao = doarEObterCodigo(doador, necessidade, 2);
        confirmar(doador, necessidade, doacao).andExpect(status().isForbidden());
    }

    @Test
    void instituicaoAlheiaConfirma_retorna403_eNaoAlteraQuantidades() throws Exception {
        long necessidade = novaNecessidade(instituicao, 10);
        long doacao = doarEObterCodigo(doador, necessidade, 2);
        Conta alheia = contas.instituicao("Alheia " + marca, "Martins");
        confirmar(alheia, necessidade, doacao).andExpect(status().isForbidden());
        minhas().andExpect(jsonPath("$.necessidades[0].quantidadeAtendida").value(0));
    }

    @Test
    void instituicaoAlheiaNaoVeHistorico_403() throws Exception {
        long necessidade = novaNecessidade(instituicao, 10);
        doarEObterCodigo(doador, necessidade, 2);
        Conta alheia = contas.instituicao("Alheia " + marca, "Martins");
        historico(alheia, necessidade).andExpect(status().isForbidden());
    }

    @Test
    void confirmaEAtualizaQuantidadeAtendidaRestanteEStatus() throws Exception {
        long necessidade = novaNecessidade(instituicao, 10);
        long primeira = doarEObterCodigo(doador, necessidade, 4);
        confirmar(instituicao, necessidade, primeira).andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidadeAtendida").value(4))
                .andExpect(jsonPath("$.quantidadeRestante").value(6))
                .andExpect(jsonPath("$.status").value("PARCIALMENTE_ATENDIDA"));
        long segunda = doarEObterCodigo(doador, necessidade, 6);
        confirmar(instituicao, necessidade, segunda).andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidadeAtendida").value(10))
                .andExpect(jsonPath("$.quantidadeRestante").value(0))
                .andExpect(jsonPath("$.status").value("ATENDIDA"));
        doar(doador, necessidade, 1).andExpect(status().isConflict());
        mockMvc.perform(get("/api/necessidades/" + necessidade)).andExpect(status().isNotFound());
    }

    @Test
    void confirmarDuasVezes_retorna409SemSomarDeNovo() throws Exception {
        long necessidade = novaNecessidade(instituicao, 10);
        long doacao = doarEObterCodigo(doador, necessidade, 4);
        confirmar(instituicao, necessidade, doacao).andExpect(status().isOk());
        confirmar(instituicao, necessidade, doacao).andExpect(status().isConflict());
        minhas().andExpect(jsonPath("$.necessidades[0].quantidadeAtendida").value(4));
    }

    @Test
    void necessidadeEncerradaAntesDaConfirmacao_retorna409SemAlterarQuantidades() throws Exception {
        long necessidade = novaNecessidade(instituicao, 10);
        long doacao = doarEObterCodigo(doador, necessidade, 4);
        mockMvc.perform(post("/api/necessidades/" + necessidade + "/encerrar").header("Authorization", instituicao.bearer()))
                .andExpect(status().isOk());
        confirmar(instituicao, necessidade, doacao).andExpect(status().isConflict());
        minhas().andExpect(jsonPath("$.necessidades[0].quantidadeAtendida").value(0))
                .andExpect(jsonPath("$.necessidades[0].status").value("ENCERRADA"));
    }

    @Test
    void doacaoMaiorQueORestante_atendidaSomaReal_restanteZero_statusAtendida() throws Exception {
        long necessidade = novaNecessidade(instituicao, 10);
        long primeira = doarEObterCodigo(doador, necessidade, 8);
        long segunda = doarEObterCodigo(doador, necessidade, 5);
        confirmar(instituicao, necessidade, primeira).andExpect(status().isOk());
        confirmar(instituicao, necessidade, segunda).andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidadeAtendida").value(13))
                .andExpect(jsonPath("$.quantidadeRestante").value(0))
                .andExpect(jsonPath("$.status").value("ATENDIDA"));
    }

    @Test
    void confirmarDoacaoDeOutraNecessidade_retorna404() throws Exception {
        long primeira = novaNecessidade(instituicao, 10);
        long segunda = novaNecessidade(instituicao, 10);
        long doacaoDaPrimeira = doarEObterCodigo(doador, primeira, 3);
        confirmar(instituicao, segunda, doacaoDaPrimeira).andExpect(status().isNotFound());
    }

    @Test
    void historico_mostraPendentesEConfirmadasMaisRecentesPrimeiro() throws Exception {
        long necessidade = novaNecessidade(instituicao, 100);
        long primeira = doarEObterCodigo(doador, necessidade, 1);
        long segunda = doarEObterCodigo(doador, necessidade, 2);
        long terceira = doarEObterCodigo(doador, necessidade, 3);
        confirmar(instituicao, necessidade, segunda).andExpect(status().isOk());
        historico(instituicao, necessidade).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].codigo", contains((int) terceira, (int) segunda, (int) primeira)))
                .andExpect(jsonPath("$[0].status").value("PENDENTE"))
                .andExpect(jsonPath("$[1].status").value("CONFIRMADA"))
                .andExpect(jsonPath("$[1].dataConfirmacao").isNotEmpty())
                .andExpect(jsonPath("$[0].dataConfirmacao").doesNotExist());
    }

    @Test
    void historico_identificaDoadorPeloNomeSemExporContato() throws Exception {
        long necessidade = novaNecessidade(instituicao, 10);
        doarEObterCodigo(doador, necessidade, 2);
        historico(instituicao, necessidade).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].doador").value("Joana Doadora"))
                .andExpect(content().string(not(containsString("email"))))
                .andExpect(content().string(not(containsString("telefone"))))
                .andExpect(content().string(not(containsString("senha"))));
    }

    @Test
    void historico_doadorNaoTemAcesso() throws Exception {
        long necessidade = novaNecessidade(instituicao, 10);
        historico(doador, necessidade).andExpect(status().isForbidden());
    }
}
