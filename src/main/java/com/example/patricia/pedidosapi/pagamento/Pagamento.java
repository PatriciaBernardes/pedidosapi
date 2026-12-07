package com.example.patricia.pedidosapi.pagamento;

import com.example.patricia.pedidosapi.pedido.Pedido;
import com.example.patricia.pedidosapi.shared.erro.RegraDeNegocioException;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "pagamento")
public class Pagamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MetodoPagamento metodo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusPagamento status;

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected Pagamento() {
        // exigido pelo Hibernate
    }

    private Pagamento(Pedido pedido, BigDecimal valor, MetodoPagamento metodo) {
        this.pedido = pedido;
        this.valor = valor;
        this.metodo = metodo;
        this.status = StatusPagamento.PENDENTE;
    }

    public static Pagamento novo(Pedido pedido, BigDecimal valor, MetodoPagamento metodo) {
        return new Pagamento(pedido, valor, metodo);
    }

    public Long getId() { return id; }
    public Pedido getPedido() { return pedido; }
    public BigDecimal getValor() { return valor; }
    public MetodoPagamento getMetodo() { return metodo; }
    public StatusPagamento getStatus() { return status; }
    public Instant getCriadoEm() { return criadoEm; }

    public void aprovar() {
        if (this.status != StatusPagamento.PENDENTE) {
            throw new RegraDeNegocioException(
                    "Pagamento " + id + " está em " + status + " e não pode ser aprovado");
        }
        this.status = StatusPagamento.APROVADO;
    }

    public void recusar() {
        if (this.status != StatusPagamento.PENDENTE) {
            throw new RegraDeNegocioException(
                    "Pagamento " + id + " está em " + status + " e não pode ser recusado");
        }
        this.status = StatusPagamento.RECUSADO;
    }
}