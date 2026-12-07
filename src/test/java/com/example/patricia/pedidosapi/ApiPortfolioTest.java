package com.example.patricia.pedidosapi;

import com.example.patricia.pedidosapi.produto.Produto;
import com.example.patricia.pedidosapi.produto.ProdutoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiPortfolioTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProdutoRepository produtoRepository;

    private Produto criarProduto(String nome, int estoque) {
        return produtoRepository.save(new Produto(nome, null, new BigDecimal("100.00"), estoque));
    }

    @Test
    void criarProdutoRetorna201ComLocation() throws Exception {
        mockMvc.perform(post("/api/v1/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Cadeira API","descricao":"Teste","preco":150.00,"estoque":5}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.ativo").value(true));
    }

    @Test
    void produtoInvalidoRetorna400ComProblemDetail() throws Exception {
        mockMvc.perform(post("/api/v1/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"","preco":-10,"estoque":-1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.campos.nome").exists());
    }

    @Test
    void criarPedidoSemIdempotencyKeyRetorna400() throws Exception {
        var produto = criarProduto("Mesa API", 5);

        mockMvc.perform(post("/api/v1/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"itens\":[{\"produtoId\":" + produto.getId() + ",\"quantidade\":1}]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void criarPedidoRetorna201EOResenviarRetornaReplay() throws Exception {
        var produto = criarProduto("Estante API", 10);
        String corpo = "{\"itens\":[{\"produtoId\":" + produto.getId() + ",\"quantidade\":2}]}";

        mockMvc.perform(post("/api/v1/pedidos")
                        .header("Idempotency-Key", "api-chave-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated())
                .andExpect(header().string("Idempotency-Replayed", "false"))
                .andExpect(header().exists("Location"));

        mockMvc.perform(post("/api/v1/pedidos")
                        .header("Idempotency-Key", "api-chave-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isOk())
                .andExpect(header().string("Idempotency-Replayed", "true"));
    }

    @Test
    void pedidoAcimaDoEstoqueRetorna422() throws Exception {
        var produto = criarProduto("Cadeira rara", 1);

        mockMvc.perform(post("/api/v1/pedidos")
                        .header("Idempotency-Key", "api-chave-2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"itens\":[{\"produtoId\":" + produto.getId() + ",\"quantidade\":99}]}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.title").value("Estoque insuficiente"));
    }

    @Test
    void pedidoInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/api/v1/pedidos/999999"))
                .andExpect(status().isNotFound());
    }
}