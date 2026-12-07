package com.example.patricia.pedidosapi.pedido;

import com.example.patricia.pedidosapi.pagamento.MetodoPagamento;
import com.example.patricia.pedidosapi.pagamento.PagamentoService;
import com.example.patricia.pedidosapi.pagamento.dto.PagamentoRequest;
import com.example.patricia.pedidosapi.pedido.dto.ItemPedidoRequest;
import com.example.patricia.pedidosapi.pedido.dto.PedidoRequest;
import com.example.patricia.pedidosapi.produto.Produto;
import com.example.patricia.pedidosapi.produto.ProdutoRepository;
import com.example.patricia.pedidosapi.shared.erro.IdempotenciaConflitanteException;
import com.example.patricia.pedidosapi.shared.erro.RegraDeNegocioException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class PedidoServiceTest {

    @Autowired
    private PedidoService pedidoService;

    @Autowired
    private PagamentoService pagamentoService;

    @Autowired
    private ProdutoRepository produtoRepository;

    private Produto criarProduto(String nome, String preco, int estoque) { // Método auxiliar para criar produtos de teste
        return produtoRepository.save(new Produto(nome, null, new BigDecimal(preco), estoque));
    }

    @Test
    void criaPedidoReservandoEstoque() { // Teste para verificar se o pedido é criado corretamente e o estoque é reservado
        var produto = criarProduto("Cadeira", "100.00", 5);
        var request = new PedidoRequest(List.of(new ItemPedidoRequest(produto.getId(), 2)));

        var resultado = pedidoService.criarPedido("chave-1", request);

        assertThat(resultado.replay()).isFalse();
        assertThat(resultado.pedido().getTotal()).isEqualByComparingTo("200.00");
        assertThat(produtoRepository.findById(produto.getId()).orElseThrow().getEstoque()).isEqualTo(3);
    }

    @Test
    void mesmaChaveDevolveOMesmoPedidoSemBaixarEstoqueDuasVezes() { // Teste para verificar se a mesma chave devolve o mesmo pedido sem baixar o estoque duas vezes
        var produto = criarProduto("Mesa", "50.00", 10);
        var request = new PedidoRequest(List.of(new ItemPedidoRequest(produto.getId(), 1)));

        var primeira = pedidoService.criarPedido("chave-2", request);
        var segunda = pedidoService.criarPedido("chave-2", request);

        assertThat(segunda.replay()).isTrue();
        assertThat(segunda.pedido().getId()).isEqualTo(primeira.pedido().getId());
        assertThat(produtoRepository.findById(produto.getId()).orElseThrow().getEstoque()).isEqualTo(9);
    }

    @Test
    void mesmaChaveComConteudoDiferenteEhConflito() {
        var produto = criarProduto("Luminária", "80.00", 10);

        pedidoService.criarPedido("chave-3",
                new PedidoRequest(List.of(new ItemPedidoRequest(produto.getId(), 1))));

        assertThatThrownBy(() -> pedidoService.criarPedido("chave-3",
                new PedidoRequest(List.of(new ItemPedidoRequest(produto.getId(), 3)))))
                .isInstanceOf(IdempotenciaConflitanteException.class);
    }

    @Test
    void pagamentoAprovadoConfirmaOPedido() {
        var produto = criarProduto("Estante", "300.00", 4);
        var pedido = pedidoService.criarPedido("chave-4",
                new PedidoRequest(List.of(new ItemPedidoRequest(produto.getId(), 1)))).pedido();

        var pagamento = pagamentoService.criar(pedido.getId(), new PagamentoRequest(MetodoPagamento.PIX));
        pagamentoService.aprovar(pagamento.getId());

        assertThat(pedidoService.buscar(pedido.getId()).getStatus()).isEqualTo(StatusPedido.PAGO);
    }

    @Test
    void naoPermiteCancelarPedidoJaPago() {
        var produto = criarProduto("Mesa de jantar", "1200.00", 2);
        var pedido = pedidoService.criarPedido("chave-5",
                new PedidoRequest(List.of(new ItemPedidoRequest(produto.getId(), 1)))).pedido();

        var pagamento = pagamentoService.criar(pedido.getId(), new PagamentoRequest(MetodoPagamento.PIX));
        pagamentoService.aprovar(pagamento.getId());

        assertThatThrownBy(() -> pedidoService.cancelar(pedido.getId()))
                .isInstanceOf(RegraDeNegocioException.class);
    }
}