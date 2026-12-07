package com.example.patricia.pedidosapi.produto;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import com.example.patricia.pedidosapi.shared.erro.EstoqueInsuficienteException;

import java.math.BigDecimal;
import java.time.Instant;

@Entity // Define a entidade JPA representando a tabela "produto" no banco de dados
@Table(name = "produto")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Define a estratégia de geração automática do ID (auto-incremento)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(length = 500)
    private String descricao;

    @Column(nullable = false, precision = 12, scale = 2) // Define a precisão e escala do campo de preço (12 dígitos no total, 2 após a vírgula), nullable = false define que o campo não pode ser nulo
    private BigDecimal preco;

    @Column(nullable = false)
    private Integer estoque;

    @Column(nullable = false)
    private boolean ativo = true;

    @CreationTimestamp // Define que o campo será preenchido automaticamente com a data e hora de criação do registro
    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm; 

    protected Produto() {
        // exigido pelo Hibernate
    }

    public Produto(String nome, String descricao, BigDecimal preco, Integer estoque) {
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.estoque = estoque;
        this.ativo = true;
    }

    public void atualizarDados(String nome, String descricao, BigDecimal preco) {
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
    }

    public void desativar() {
        this.ativo = false;
    }

    public void ativar() {
        this.ativo = true;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public BigDecimal getPreco() { return preco; }
    public Integer getEstoque() { return estoque; }
    public boolean isAtivo() { return ativo; }
    public Instant getCriadoEm() { return criadoEm; }

    public void reservarEstoque(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser positiva"); // Lança uma exceção se a quantidade for menor ou igual a zero
        }
        if (this.estoque < quantidade) {
            throw new EstoqueInsuficienteException(
                    "Estoque insuficiente para " + nome + ": disponível " + estoque + ", solicitado " + quantidade);
        }
        this.estoque -= quantidade;
    }

    public void devolverEstoque(int quantidade) {
        this.estoque += quantidade;
    }
}