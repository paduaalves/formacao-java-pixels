package br.com.padua.model;

import br.com.padua.enums.StatusPedido;
import java.util.ArrayList;
import java.util.List;

/*
 * ENTIDADE DE MODELO (pronta para virar @Entity no Hibernate).
 * Apenas atributos, construtores, getters e setters.
 * Toda lógica de fechar, pagar, status, frete e totais fica em PedidoService.
 */
public class Pedido {

    private Cliente cliente;
    private List<ItemPedido> itens;
    private Double percentualDesconto;
    private StatusPedido status;

    public Pedido() {
        this.itens = new ArrayList<>();
        this.percentualDesconto = 0.0;
        this.status = StatusPedido.ABERTO;
    }

    public Pedido(Cliente cliente) {
        this();
        this.cliente = cliente;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }

    public void setItens(List<ItemPedido> itens) {
        this.itens = itens;
    }

    public Double getPercentualDesconto() {
        return percentualDesconto;
    }

    public void setPercentualDesconto(Double percentualDesconto) {
        this.percentualDesconto = percentualDesconto;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public void setStatus(StatusPedido status) {
        this.status = status;
    }
}
