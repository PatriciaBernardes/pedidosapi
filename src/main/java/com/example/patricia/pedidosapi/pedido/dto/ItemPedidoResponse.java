package com.example.patricia.pedidosapi.pedido.dto;

import java.math.BigDecimal;

public record ItemPedidoResponse(
        Long produtoId,
        String produtoNome,
        Integer quantidade,
        BigDecimal precoUnitario,
        BigDecimal subtotal
) {
}