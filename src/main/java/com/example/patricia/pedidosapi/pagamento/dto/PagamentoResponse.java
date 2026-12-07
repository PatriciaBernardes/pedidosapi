package com.example.patricia.pedidosapi.pagamento.dto;

import com.example.patricia.pedidosapi.pagamento.MetodoPagamento;
import com.example.patricia.pedidosapi.pagamento.StatusPagamento;

import java.math.BigDecimal;
import java.time.Instant;

public record PagamentoResponse(
        Long id,
        Long pedidoId,
        BigDecimal valor,
        MetodoPagamento metodo,
        StatusPagamento status,
        Instant criadoEm
) {
}