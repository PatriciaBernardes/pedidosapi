package com.example.patricia.pedidosapi.pagamento;

import com.example.patricia.pedidosapi.pagamento.dto.PagamentoResponse;

public final class PagamentoMapper { //Classe utilitária para mapear objetos Pagamento para PagamentoResponse

    private PagamentoMapper() {
    }

    public static PagamentoResponse toResponse(Pagamento pagamento) {
        return new PagamentoResponse(
                pagamento.getId(),
                pagamento.getPedido().getId(),
                pagamento.getValor(),
                pagamento.getMetodo(),
                pagamento.getStatus(),
                pagamento.getCriadoEm()
        );
    }
}