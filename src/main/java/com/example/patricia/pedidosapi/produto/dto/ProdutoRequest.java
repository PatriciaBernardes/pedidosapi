package com.example.patricia.pedidosapi.produto.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProdutoRequest(

        @NotBlank(message = "nome é obrigatório")
        @Size(max = 120, message = "nome deve ter no máximo 120 caracteres")
        String nome,

        @Size(max = 500, message = "descrição deve ter no máximo 500 caracteres")
        String descricao,

        @NotNull(message = "preço é obrigatório")
        @DecimalMin(value = "0.00", message = "preço não pode ser negativo")
        @Digits(integer = 10, fraction = 2, message = "preço deve ter no máximo 2 casas decimais")
        BigDecimal preco,

        @NotNull(message = "estoque é obrigatório")
        @Min(value = 0, message = "estoque não pode ser negativo")
        Integer estoque
) {
}