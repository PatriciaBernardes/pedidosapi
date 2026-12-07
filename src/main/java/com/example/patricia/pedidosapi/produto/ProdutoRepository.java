package com.example.patricia.pedidosapi.produto;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    Page<Produto> findByAtivoTrue(Pageable pageable); // Listar produtos ativos com paginação

    boolean existsByNomeIgnoreCase(String nome); // Verificar se já existe um produto com o mesmo nome (case insensitive)

    @Lock(LockModeType.PESSIMISTIC_WRITE) // Bloqueio pessimista para evitar problemas de concorrência ao atualizar o estoque
    @Query("select p from Produto p where p.id = :id")
    Optional<Produto> buscarParaAtualizacaoDeEstoque(@Param("id") Long id);
}