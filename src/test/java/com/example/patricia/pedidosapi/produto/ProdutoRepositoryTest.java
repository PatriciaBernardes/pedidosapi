package com.example.patricia.pedidosapi.produto;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class ProdutoRepositoryTest {

    @Autowired
    private ProdutoRepository produtoRepository;

    @Test
    void salvaEBuscaProduto() { // Teste para verificar se o método save e findById funcionam corretamente
        var produto = new Produto("Cadeira", "Cadeira de escritório", new BigDecimal("349.90"), 10);
        var salvo = produtoRepository.save(produto);

        var encontrado = produtoRepository.findById(salvo.getId());

        assertThat(encontrado).isPresent();
        assertThat(encontrado.get().getNome()).isEqualTo("Cadeira");
        assertThat(encontrado.get().getPreco()).isEqualByComparingTo("349.90");
    }

    @Test
    void buscaComLockPessimista() { // Teste para verificar se o método buscarParaAtualizacaoDeEstoque funciona corretamente com lock pessimista
        var produto = produtoRepository.save(
                new Produto("Mesa", null, new BigDecimal("899.00"), 3));

        var travado = produtoRepository.buscarParaAtualizacaoDeEstoque(produto.getId());

        assertThat(travado).isPresent();
        assertThat(travado.get().getEstoque()).isEqualTo(3);
    }
}