package com.example.patricia.pedidosapi.pedido;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.example.patricia.pedidosapi.shared.erro.RegraDeNegocioException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedido")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING) // Define que o campo será armazenado como uma string no banco de dados, representando o valor do enum
    @Column(nullable = false, length = 30)
    private StatusPedido status;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @UpdateTimestamp
    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    // Define o relacionamento One-to-Many com a entidade ItemPedido, indicando que um pedido pode ter vários itens. 
    // O mapeamento é feito pelo atributo "pedido" na classe ItemPedido.
    // O cascade = CascadeType.ALL indica que todas as operações (persistir, atualizar, remover) realizadas no pedido serão propagadas para os itens associados. 
    // O orphanRemoval = true indica que se um item for removido da lista de itens do pedido, ele será automaticamente removido do banco de dados.
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemPedido> itens = new ArrayList<>();

    protected Pedido() {
        // exigido pelo Hibernate
    }

    private Pedido(StatusPedido status) {
        this.status = status;
        this.total = BigDecimal.ZERO;
    }

    public static Pedido novo() {
        return new Pedido(StatusPedido.AGUARDANDO_PAGAMENTO);
    }

    public void adicionarItem(ItemPedido item) {
        itens.add(item);
        item.vincularA(this);
        this.total = this.total.add(item.subtotal());
    }

    public Long getId() { return id; }
    public StatusPedido getStatus() { return status; }
    public BigDecimal getTotal() { return total; }
    public Instant getCriadoEm() { return criadoEm; }
    public Instant getAtualizadoEm() { return atualizadoEm; }
    public List<ItemPedido> getItens() { return List.copyOf(itens); }


        public void marcarComoPago() {
        if (this.status != StatusPedido.AGUARDANDO_PAGAMENTO) {
            throw new RegraDeNegocioException(
                    "Pedido " + id + " está em " + status + " e não pode ser marcado como pago");
        }
        this.status = StatusPedido.PAGO;
    }

    public void cancelar() {
        if (this.status != StatusPedido.AGUARDANDO_PAGAMENTO) {
            throw new RegraDeNegocioException(
                    "Pedido " + id + " está em " + status + " e não pode ser cancelado");
        }
        this.status = StatusPedido.CANCELADO;
    }

    public boolean estaAguardandoPagamento() {
        return this.status == StatusPedido.AGUARDANDO_PAGAMENTO;
    }
}