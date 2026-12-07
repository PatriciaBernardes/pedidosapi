package com.example.patricia.pedidosapi.shared.idempotencia;

import com.example.patricia.pedidosapi.pedido.Pedido;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "idempotencia")
public class Idempotencia {

    @Id
    @Column(length = 80, nullable = false)
    private String chave;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @Column(name = "hash_requisicao", nullable = false, length = 64)
    private String hashRequisicao;

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected Idempotencia() {
    }

    public Idempotencia(String chave, Pedido pedido, String hashRequisicao) {
        this.chave = chave;
        this.pedido = pedido;
        this.hashRequisicao = hashRequisicao;
    }

    public String getChave() { return chave; }
    public Pedido getPedido() { return pedido; }
    public String getHashRequisicao() { return hashRequisicao; }
    public Instant getCriadoEm() { return criadoEm; }
}