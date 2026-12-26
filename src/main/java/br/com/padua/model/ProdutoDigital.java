package br.com.padua.model;

/*
 * ENTIDADE DE MODELO (pronta para virar @Entity no Hibernate).
 * Apenas atributos, construtores, getters e setters.
 * A regra de estoque/entrega digital fica em ProdutoService e PedidoService.
 */
public class ProdutoDigital extends Produto {

    private String linkDownload;

    public ProdutoDigital() {
    }

    public ProdutoDigital(Integer id, String nome, Double preco, Categoria categoria, String linkDownload) {
        super(id, nome, preco, 0, categoria);
        this.linkDownload = linkDownload;
    }

    public String getLinkDownload() {
        return linkDownload;
    }

    public void setLinkDownload(String linkDownload) {
        this.linkDownload = linkDownload;
    }
}
