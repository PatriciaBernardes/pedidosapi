package com.example.patricia.pedidosapi.pagamento;

import com.example.patricia.pedidosapi.pagamento.dto.PagamentoRequest;
import com.example.patricia.pedidosapi.pedido.PedidoRepository;
import com.example.patricia.pedidosapi.shared.erro.RecursoNaoEncontradoException;
import com.example.patricia.pedidosapi.shared.erro.RegraDeNegocioException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true) //@Transactional(readOnly = true) indica que os métodos da classe não irão modificar o banco de dados, a menos que seja explicitamente indicado com @Transactional em métodos específicos.
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final PedidoRepository pedidoRepository;

    public PagamentoService(PagamentoRepository pagamentoRepository, PedidoRepository pedidoRepository) {
        this.pagamentoRepository = pagamentoRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional
    public Pagamento criar(Long pedidoId, PagamentoRequest request) {
        var pedido = pedidoRepository.buscarComItens(pedidoId) //Busca o pedido com os itens associados usando o método buscarComItens do PedidoRepository
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido " + pedidoId + " não encontrado"));

        if (!pedido.estaAguardandoPagamento()) { //Verifica se o pedido está aguardando pagamento usando o método estaAguardandoPagamento do Pedido
            throw new RegraDeNegocioException( //Lança uma exceção de regra de negócio caso o pedido não esteja aguardando pagamento
                    "Pedido " + pedidoId + " está em " + pedido.getStatus() + " e não aceita novo pagamento");
        }
        if (pagamentoRepository.existsByPedidoIdAndStatus(pedidoId, StatusPagamento.APROVADO)) { //Verifica se já existe algum pagamento aprovado para o pedido usando o método existsByPedidoIdAndStatus do PagamentoRepository
            throw new RegraDeNegocioException("Pedido " + pedidoId + " já possui pagamento aprovado");
        }

        var pagamento = Pagamento.novo(pedido, pedido.getTotal(), request.metodo()); //Cria um novo pagamento usando o método estático novo da classe Pagamento, passando o pedido, o total do pedido e o método de pagamento do request
        return pagamentoRepository.save(pagamento);
    }

    public List<Pagamento> listarPorPedido(Long pedidoId) { //Lista todos os pagamentos de um pedido específico usando o método findByPedidoIdOrderByCriadoEmDesc do PagamentoRepository, que retorna os pagamentos ordenados pela data de criação em ordem decrescente
        return pagamentoRepository.findByPedidoIdOrderByCriadoEmDesc(pedidoId);
    }

    @Transactional
    public Pagamento aprovar(Long pagamentoId) { //Aprova um pagamento específico, marcando o pagamento como aprovado e o pedido associado como pago
        var pagamento = pagamentoRepository.findById(pagamentoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pagamento " + pagamentoId + " não encontrado"));

        pagamento.aprovar();

        var pedido = pedidoRepository.buscarComItens(pagamento.getPedido().getId()) //Busca o pedido associado ao pagamento usando o método buscarComItens do PedidoRepository, garantindo que os itens do pedido sejam carregados junto com o pedido para evitar problemas de N+1
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido do pagamento não encontrado"));
        pedido.marcarComoPago();

        return pagamento;
    }

    @Transactional
    public Pagamento recusar(Long pagamentoId) {
        var pagamento = pagamentoRepository.findById(pagamentoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pagamento " + pagamentoId + " não encontrado"));

        pagamento.recusar();
        return pagamento;
    }
}