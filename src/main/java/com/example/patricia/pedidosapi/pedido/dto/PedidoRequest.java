package com.example.patricia.pedidosapi.pedido.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record PedidoRequest(

        @NotEmpty(message = "o pedido deve ter ao menos um item")
        List<@Valid ItemPedidoRequest> itens //@valid garante que cada item da lista seja validado de acordo com as anotações presentes na classe ItemPedidoRequest
) {
}