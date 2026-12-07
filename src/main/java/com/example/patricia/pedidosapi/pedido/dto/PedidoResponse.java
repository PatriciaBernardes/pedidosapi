package com.example.patricia.pedidosapi.pedido.dto;

import com.example.patricia.pedidosapi.pedido.StatusPedido;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record PedidoResponse(
        Long id,
        StatusPedido status,
        BigDecimal total,
        Instant criadoEm,
        List<ItemPedidoResponse> itens
) {
}