package com.example.patricia.pedidosapi.produto.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ProdutoResponse(
        Long id,
        String nome,
        String descricao,
        BigDecimal preco,
        Integer estoque,
        boolean ativo,
        Instant criadoEm
) {
}