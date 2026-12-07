package com.example.patricia.pedidosapi.pedido.dto;

import com.example.patricia.pedidosapi.pedido.StatusPedido;

import java.math.BigDecimal;
import java.time.Instant;

public record PedidoResumoResponse(
        Long id,
        StatusPedido status,
        BigDecimal total,
        Instant criadoEm
) {
}