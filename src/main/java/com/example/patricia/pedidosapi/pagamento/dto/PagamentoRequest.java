package com.example.patricia.pedidosapi.pagamento.dto;

import com.example.patricia.pedidosapi.pagamento.MetodoPagamento;
import jakarta.validation.constraints.NotNull;

public record PagamentoRequest(

        @NotNull(message = "método de pagamento é obrigatório")
        MetodoPagamento metodo
) {
}