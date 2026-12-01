package lanchonete.demo.database.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tb_mesas")
public class Mesa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer numeroMesa;

    @Enumerated(EnumType.STRING)
    private StatusMesa status = StatusMesa.ABERTA;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "mesa_id")
    private List<ItemPedido> itens = new ArrayList<>();

    public Mesa() {}

    public Mesa(Integer numeroMesa) {
        this.numeroMesa = numeroMesa;
        this.status = StatusMesa.ABERTA;
    }

    @SuppressWarnings("null")
    public BigDecimal calcularTotal() {
        if (itens == null) return BigDecimal.ZERO;
        return itens.stream()
                .map(ItemPedido::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getNumeroMesa() { return numeroMesa; }
    public void setNumeroMesa(Integer numeroMesa) { this.numeroMesa = numeroMesa; }
    public StatusMesa getStatus() { return status; }
    public void setStatus(StatusMesa status) { this.status = status; }
    public List<ItemPedido> getItens() { return itens; }
    public void setItens(List<ItemPedido> itens) { this.itens = itens; }
}