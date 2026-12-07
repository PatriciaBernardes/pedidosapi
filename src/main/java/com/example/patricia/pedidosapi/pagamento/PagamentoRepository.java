package com.example.patricia.pedidosapi.pagamento;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {

    List<Pagamento> findByPedidoIdOrderByCriadoEmDesc(Long pedidoId); //Listar pagamentos de um pedido específico, ordenados pela data de criação em ordem decrescente

    boolean existsByPedidoIdAndStatus(Long pedidoId, StatusPagamento status); //Verificar se existe algum pagamento com um determinado pedido e status específico (por exemplo, PAGO)
}