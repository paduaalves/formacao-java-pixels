package br.com.padua.model;

/*
 * CLASSE BASE DE MODELO (pronta para mapeamento de herança no Hibernate).
 * Apenas atributos, construtores, getters e setters.
 * Cálculos de subtotal e descrição ficam nos serviços.
 */
public abstract class Item {

    private Produto produto;
    private Integer quantidade;

    public Item() {
    }

    public Item(Produto produto, Integer quantidade) {
        this.produto = produto;
        this.quantidade = quantidade;
    }

    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto produto) {
        this.produto = produto;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }
}
