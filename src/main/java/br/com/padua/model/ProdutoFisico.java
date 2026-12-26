package br.com.padua.model;

/*
 * ENTIDADE DE MODELO (pronta para virar @Entity no Hibernate).
 * Apenas atributos, construtores, getters e setters.
 * O cálculo de frete fica em ProdutoService.
 */
public class ProdutoFisico extends Produto {

    private Double pesoKg;

    public ProdutoFisico() {
    }

    public ProdutoFisico(Integer id, String nome, Double preco, Integer estoque, Categoria categoria, Double pesoKg) {
        super(id, nome, preco, estoque, categoria);
        this.pesoKg = pesoKg;
    }

    public Double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(Double pesoKg) {
        this.pesoKg = pesoKg;
    }
}
