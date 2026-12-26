package br.com.padua.model;

/*
 * ENTIDADE DE MODELO (pronta para virar @Entity no Hibernate).
 * Apenas construtores; getters e setters vêm de Item.
 * Operações de quantidade e subtotal ficam em CarrinhoService.
 */
public class ItemCarrinho extends Item {

    public ItemCarrinho() {
    }

    public ItemCarrinho(Produto produto, Integer quantidade) {
        super(produto, quantidade);
    }
}
