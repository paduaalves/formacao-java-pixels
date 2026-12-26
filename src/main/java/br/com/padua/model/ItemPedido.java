package br.com.padua.model;

/*
 * ENTIDADE DE MODELO (pronta para virar @Entity no Hibernate).
 * Guarda a "foto" do preço unitário no momento da compra.
 * Apenas atributos, construtores, getters e setters.
 */
public class ItemPedido extends Item {

    private Double precoUnitario;

    public ItemPedido() {
    }

    public ItemPedido(Produto produto, Integer quantidade, Double precoUnitario) {
        super(produto, quantidade);
        this.precoUnitario = precoUnitario;
    }

    public Double getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(Double precoUnitario) {
        this.precoUnitario = precoUnitario;
    }
}
