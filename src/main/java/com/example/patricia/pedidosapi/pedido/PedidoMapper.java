package com.example.patricia.pedidosapi.pedido;

import com.example.patricia.pedidosapi.pedido.dto.ItemPedidoResponse;
import com.example.patricia.pedidosapi.pedido.dto.PedidoResponse;
import com.example.patricia.pedidosapi.pedido.dto.PedidoResumoResponse;

public final class PedidoMapper { //Classe utilitária para mapear objetos Pedido para PedidoResponse

    private PedidoMapper() {
    }

    public static PedidoResponse toResponse(Pedido pedido) {
        return new PedidoResponse(
                pedido.getId(),
                pedido.getStatus(),
                pedido.getTotal(),
                pedido.getCriadoEm(),
                pedido.getItens().stream()
                        .map(PedidoMapper::toItemResponse)
                        .toList()
        );
    }

    private static ItemPedidoResponse toItemResponse(ItemPedido item) {
        return new ItemPedidoResponse(
                item.getProduto().getId(),
                item.getProduto().getNome(),
                item.getQuantidade(),
                item.getPrecoUnitario(),
                item.subtotal()
        );
    }

        public static PedidoResumoResponse toResumo(Pedido pedido) { //Método para mapear um objeto Pedido para PedidoResumoResponse, retornando apenas os campos essenciais do pedido
        return new PedidoResumoResponse(
                pedido.getId(),
                pedido.getStatus(),
                pedido.getTotal(),
                pedido.getCriadoEm()
        );
    }
}