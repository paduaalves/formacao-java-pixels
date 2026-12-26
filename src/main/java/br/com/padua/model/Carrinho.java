package br.com.padua.model;

import java.util.ArrayList;
import java.util.List;

/*
 * ENTIDADE DE MODELO (pronta para virar @Entity no Hibernate).
 * Apenas atributos, construtores, getters e setters.
 * Toda lógica de adicionar, remover, descontos, frete e finalizar fica em CarrinhoService.
 */
public class Carrinho {

    private Cliente cliente;
    private List<ItemCarrinho> itens;
    private Double percentualDesconto;

    public Carrinho() {
        this.itens = new ArrayList<>();
        this.percentualDesconto = 0.0;
    }

    public Carrinho(Cliente cliente) {
        this();
        this.cliente = cliente;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public List<ItemCarrinho> getItens() {
        return itens;
    }

    public void setItens(List<ItemCarrinho> itens) {
        this.itens = itens;
    }

    public Double getPercentualDesconto() {
        return percentualDesconto;
    }

    public void setPercentualDesconto(Double percentualDesconto) {
        this.percentualDesconto = percentualDesconto;
    }
}
