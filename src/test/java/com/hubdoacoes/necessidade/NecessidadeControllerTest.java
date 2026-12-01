package com.hubdoacoes.necessidade;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hubdoacoes.apoio.Contas;
import com.hubdoacoes.apoio.Contas.Conta;
import com.hubdoacoes.necessidade.domain.entity.Categoria;
import com.hubdoacoes.necessidade.domain.entity.Necessidade;
import com.hubdoacoes.necessidade.domain.entity.UnidadeMedida;
import com.hubdoacoes.necessidade.repository.NecessidadeRepository;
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
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class NecessidadeControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper json;
    @Autowired NecessidadeRepository necessidadeRepository;

    Contas contas;
    Conta instituicao;
    String marca;

    @BeforeEach
    void preparar() throws Exception {
        contas = new Contas(mockMvc, json);
        marca = "item" + UUID.randomUUID().toString().replace("-", "");
        instituicao = contas.instituicao("Casa " + marca, "Bairro" + marca);
    }

    String corpo(String item, String categoria, int quantidade) {
        return """
                {"item":"%s","descricao":"Descrição de %s","categoria":"%s","quantidadeNecessaria":%d,"unidade":"KG"}
                """.formatted(item, item, categoria, quantidade);
    }

    ResultActions cadastrar(Conta conta, String corpo) throws Exception {
        var req = post("/api/necessidades").contentType(MediaType.APPLICATION_JSON).content(corpo);
        return mockMvc.perform(conta == null ? req : req.header("Authorization", conta.bearer()));
    }

    long cadastrarEObterCodigo(Conta conta, String item, String categoria, int quantidade) throws Exception {
        String resposta = cadastrar(conta, corpo(item, categoria, quantidade)).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(resposta).get("codigo").asLong();
    }

    ResultActions listar(String parametros) throws Exception {
        return mockMvc.perform(get("/api/necessidades" + parametros));
    }

    @Test
    void instituicaoCadastra_retorna201StatusABERTA() throws Exception {
        cadastrar(instituicao, corpo(marca, "ALIMENTOS", 120))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").isNumber())
                .andExpect(jsonPath("$.status").value("ABERTA"))
                .andExpect(jsonPath("$.quantidadeAtendida").value(0))
                .andExpect(jsonPath("$.quantidadeRestante").value(120))
                .andExpect(jsonPath("$.unidade").value("KG"));
    }

    @Test
    void doadorCadastrando_retorna403() throws Exception {
        cadastrar(contas.doador("Doador"), corpo(marca, "ALIMENTOS", 10)).andExpect(status().isForbidden());
    }

    @Test
    void semToken_cadastrando_retorna401() throws Exception {
        cadastrar(null, corpo(marca, "ALIMENTOS", 10)).andExpect(status().isUnauthorized());
    }

    @Test
    void quantidadeZero_retorna400ComCampo() throws Exception {
        cadastrar(instituicao, corpo(marca, "ALIMENTOS", 0))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[*].campo", contains("quantidadeNecessaria")));
    }

    @Test
    void camposObrigatoriosAusentes_listamCadaCampo() throws Exception {
        cadastrar(instituicao, "{\"quantidadeNecessaria\":5}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[*].campo",
                        org.hamcrest.Matchers.containsInAnyOrder("item", "descricao", "categoria", "unidade")));
    }

    @Test
    void encerrarPorOutraInstituicao_retorna403() throws Exception {
        long codigo = cadastrarEObterCodigo(instituicao, marca, "ROUPAS", 10);
        Conta outra = contas.instituicao("Outra " + marca, "Centro");
        mockMvc.perform(post("/api/necessidades/" + codigo + "/encerrar").header("Authorization", outra.bearer()))
                .andExpect(status().isForbidden());
        listar("?busca=" + marca).andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void encerrar_removeDaConsultaPublicaEPreservaNaAreaDaInstituicao() throws Exception {
        long codigo = cadastrarEObterCodigo(instituicao, marca, "ROUPAS", 10);
        mockMvc.perform(post("/api/necessidades/" + codigo + "/encerrar").header("Authorization", instituicao.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ENCERRADA"));
        listar("?busca=" + marca).andExpect(jsonPath("$", empty()));
        mockMvc.perform(get("/api/necessidades/" + codigo)).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/instituicoes/me/necessidades").header("Authorization", instituicao.bearer()))
                .andExpect(jsonPath("$.necessidades[0].status").value("ENCERRADA"));
    }

    @Test
    void encerrarDuasVezes_retorna409() throws Exception {
        long codigo = cadastrarEObterCodigo(instituicao, marca, "ROUPAS", 10);
        var encerrar = post("/api/necessidades/" + codigo + "/encerrar").header("Authorization", instituicao.bearer());
        mockMvc.perform(encerrar).andExpect(status().isOk());
        mockMvc.perform(encerrar).andExpect(status().isConflict());
    }

    @Test
    void encerrarInexistente_retorna404() throws Exception {
        mockMvc.perform(post("/api/necessidades/99999999/encerrar").header("Authorization", instituicao.bearer()))
                .andExpect(status().isNotFound());
    }

    @Test
    void listaSoMostraAbertaEParcialmenteAtendida() throws Exception {
        long aberta = cadastrarEObterCodigo(instituicao, marca + "a", "ALIMENTOS", 10);
        long parcial = cadastrarEObterCodigo(instituicao, marca + "b", "ALIMENTOS", 10);
        long atendida = cadastrarEObterCodigo(instituicao, marca + "c", "ALIMENTOS", 10);
        long encerrada = cadastrarEObterCodigo(instituicao, marca + "d", "ALIMENTOS", 10);
        receber(parcial, 4);
        receber(atendida, 10);
        mockMvc.perform(post("/api/necessidades/" + encerrada + "/encerrar").header("Authorization", instituicao.bearer()));
        listar("?busca=" + marca)
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].codigo", org.hamcrest.Matchers.containsInAnyOrder((int) aberta, (int) parcial)))
                .andExpect(jsonPath("$[?(@.codigo==" + parcial + ")].status").value("PARCIALMENTE_ATENDIDA"));
    }

    private void receber(long codigo, int quantidade) throws Exception {
        Conta doador = contas.doador("Doador");
        String resposta = mockMvc.perform(post("/api/necessidades/" + codigo + "/doacoes")
                        .header("Authorization", doador.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantidade\":" + quantidade + "}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long codigoDoacao = json.readTree(resposta).get("codigo").asLong();
        mockMvc.perform(post("/api/necessidades/" + codigo + "/doacoes/" + codigoDoacao + "/confirmar")
                        .header("Authorization", instituicao.bearer()))
                .andExpect(status().isOk());
    }

    @Test
    void buscaPorItem_parcialESemDiferenciarMaiusculas() throws Exception {
        cadastrarEObterCodigo(instituicao, "Arroz" + marca, "ALIMENTOS", 10);
        listar("?busca=ARROZ" + marca.substring(0, 8).toUpperCase())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].item").value("Arroz" + marca));
    }

    @Test
    void buscaPorNomeDaInstituicao() throws Exception {
        cadastrarEObterCodigo(instituicao, "Feijao" + marca, "ALIMENTOS", 10);
        listar("?busca=Casa " + marca)
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].instituicao.nome").value("Casa " + marca));
    }

    @Test
    void buscaPorBairro() throws Exception {
        cadastrarEObterCodigo(instituicao, "Sabao" + marca, "HIGIENE", 10);
        listar("?busca=bairro" + marca)
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].instituicao.bairro").value("Bairro" + marca));
    }

    @Test
    void filtroPorCategoria() throws Exception {
        cadastrarEObterCodigo(instituicao, marca + "x", "ALIMENTOS", 10);
        cadastrarEObterCodigo(instituicao, marca + "y", "ROUPAS", 10);
        listar("?busca=" + marca + "&categoria=ROUPAS")
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].categoria").value("ROUPAS"));
    }

    @Test
    void categoriaInvalida_retorna400() throws Exception {
        listar("?categoria=INVENTADA").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("categoria"));
    }

    @Test
    void semResultado_retornaListaVaziaComStatus200() throws Exception {
        listar("?busca=nada" + marca).andExpect(status().isOk()).andExpect(jsonPath("$", empty()));
    }

    @Test
    void buscaVaziaEspacosOuCuringas_naoQuebra() throws Exception {
        cadastrarEObterCodigo(instituicao, marca, "ALIMENTOS", 10);
        listar("").andExpect(status().isOk());
        listar("?busca=").andExpect(status().isOk());
        listar("?busca=%20%20%20").andExpect(status().isOk());
        listar("?busca=%25").andExpect(status().isOk()).andExpect(jsonPath("$[?(@.item=='" + marca + "')]", empty()));
        listar("?busca=_").andExpect(status().isOk()).andExpect(jsonPath("$[?(@.item=='" + marca + "')]", empty()));
        listar("?busca=!").andExpect(status().isOk());
    }

    @Test
    void respostaPublica_naoExpoeDadosDeContaNemSenha() throws Exception {
        cadastrarEObterCodigo(instituicao, marca, "ALIMENTOS", 10);
        listar("?busca=" + marca).andExpect(status().isOk())
                .andExpect(content().string(not(containsString("email"))))
                .andExpect(content().string(not(containsString("senha"))))
                .andExpect(content().string(not(containsString("telefone"))));
    }

    @Test
    void detalheDisponivel_trazOrientacoesDeEntrega() throws Exception {
        long codigo = cadastrarEObterCodigo(instituicao, marca, "ALIMENTOS", 10);
        mockMvc.perform(get("/api/necessidades/" + codigo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.item").value(marca))
                .andExpect(jsonPath("$.instituicao.nome").value("Casa " + marca))
                .andExpect(jsonPath("$.orientacoes.endereco").value("Rua A, 10 - Bairro" + marca + ", Uberlândia/MG"))
                .andExpect(jsonPath("$.orientacoes.horarios").value("Seg a sex, 9h às 17h"))
                .andExpect(jsonPath("$.orientacoes.condicoes").value("Itens limpos e em bom estado"))
                .andExpect(jsonPath("$.orientacoes.telefone").value("3433334444"));
    }

    @Test
    void instituicaoVeApenasAsProprias_comContadores() throws Exception {
        Conta outra = contas.instituicao("Outra " + marca, "Centro");
        cadastrarEObterCodigo(outra, marca + "alheia", "ROUPAS", 10);
        long a = cadastrarEObterCodigo(instituicao, marca + "1", "ALIMENTOS", 10);
        long b = cadastrarEObterCodigo(instituicao, marca + "2", "ALIMENTOS", 10);
        long c = cadastrarEObterCodigo(instituicao, marca + "3", "ALIMENTOS", 10);
        receber(b, 10);
        mockMvc.perform(post("/api/necessidades/" + c + "/encerrar").header("Authorization", instituicao.bearer()));
        mockMvc.perform(get("/api/instituicoes/me/necessidades").header("Authorization", instituicao.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.abertas").value(1))
                .andExpect(jsonPath("$.atendidas").value(1))
                .andExpect(jsonPath("$.necessidades", hasSize(3)))
                .andExpect(jsonPath("$.necessidades[*].codigo", contains((int) c, (int) b, (int) a)));
    }

    @Test
    void minhasNecessidades_exigemPerfilInstituicao() throws Exception {
        mockMvc.perform(get("/api/instituicoes/me/necessidades")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/instituicoes/me/necessidades").header("Authorization", contas.doador("D").bearer()))
                .andExpect(status().isForbidden());
    }

    @Test
    void listaCom5000NecessidadesRespondeEmMenosDe3Segundos() throws Exception {
        var lote = new java.util.ArrayList<Necessidade>();
        for (int i = 0; i < 5000; i++) {
            lote.add(new Necessidade("Volume" + marca + i, "Item de volume", Categoria.OUTROS, 10, UnidadeMedida.UNIDADES,
                    instituicao.codigo()));
        }
        necessidadeRepository.saveAll(lote);
        long inicio = System.nanoTime();
        listar("").andExpect(status().isOk());
        long milissegundos = (System.nanoTime() - inicio) / 1_000_000;
        System.out.println("RNF03: lista com >= 5000 necessidades respondeu em " + milissegundos + " ms");
        org.assertj.core.api.Assertions.assertThat(milissegundos).isLessThan(3000);
    }
}
