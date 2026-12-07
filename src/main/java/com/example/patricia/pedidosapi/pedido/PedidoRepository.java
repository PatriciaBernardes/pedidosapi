package com.example.patricia.pedidosapi.pedido;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    Page<Pedido> findByStatus(StatusPedido status, Pageable pageable); // Listar pedidos por status com paginação

    @Query("""
            select distinct p from Pedido p
            left join fetch p.itens i
            left join fetch i.produto
            where p.id = :id
            """)
    Optional<Pedido> buscarComItens(@Param("id") Long id); // Buscar pedido com itens e produtos associados usando fetch join para evitar N+1

    boolean existsByItens_Produto_IdAndStatusNot(Long produtoId, StatusPedido status); // Verificar se existe algum pedido com um determinado produto que não esteja em um status específico (por exemplo, CANCELADO)
}