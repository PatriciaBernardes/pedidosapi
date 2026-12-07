package com.example.patricia.pedidosapi.produto;

import com.example.patricia.pedidosapi.produto.dto.ProdutoResponse;

public final class ProdutoMapper { //Classe utilitária para mapear objetos Produto para ProdutoResponse

    private ProdutoMapper() {
    }

    public static ProdutoResponse toResponse(Produto produto) {
        return new ProdutoResponse(
                produto.getId(),
                produto.getNome(),
                produto.getDescricao(),
                produto.getPreco(),
                produto.getEstoque(),
                produto.isAtivo(),
                produto.getCriadoEm()
        );
    }
}