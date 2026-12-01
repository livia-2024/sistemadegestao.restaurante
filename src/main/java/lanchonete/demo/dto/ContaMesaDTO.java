package lanchonete.demo.dto;

import lanchonete.demo.database.model.ItemPedido;
import lanchonete.demo.database.model.StatusMesa;
import java.math.BigDecimal;
import java.util.List;

public class ContaMesaDTO {
    private Long id;
    private Integer numeroMesa;
    private StatusMesa status;
    private List<ItemPedido> itens;
    private BigDecimal valorTotal;

    public ContaMesaDTO(Long id, Integer numeroMesa, StatusMesa status, List<ItemPedido> itens, BigDecimal valorTotal) {
        this.id = id;
        this.numeroMesa = numeroMesa;
        this.status = status;
        this.itens = itens;
        this.valorTotal = valorTotal;
    }

    public Long getId() { return id; }
    public Integer getNumeroMesa() { return numeroMesa; }
    public StatusMesa getStatus() { return status; }
    public List<ItemPedido> getItens() { return itens; }
    public BigDecimal getValorTotal() { return valorTotal; }
}