package br.com.padua.controller;

import br.com.padua.exception.RegraDeNegocioException;
import br.com.padua.model.Administrador;
import br.com.padua.model.Categoria;
import br.com.padua.model.Produto;
import br.com.padua.model.ProdutoDigital;
import br.com.padua.model.ProdutoFisico;
import br.com.padua.service.ProdutoService;

/*
 * SIMULAÇÃO DE CONTROLLER (futuro CatalogoBean do JSF).
 *
 * Responsabilidades:
 *   - Receber a ação do usuário (aqui simulada no main)
 *   - Delegar regras e consultas ao ProdutoService
 *   - Exibir os dados ou mensagens de erro (hoje no console; amanhã na página XHTML)
 *
 * Repare: nenhuma regra de negócio (cálculo de estoque, filtro com stream,
 * validação de preço) fica escrita aqui.
 */
public class CatalogoMain {

    private final ProdutoService produtoService;

    public CatalogoMain(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    public static void main(String[] args) {
        ProdutoService produtoService = new ProdutoService();
        Administrador carlos = new Administrador(3, "Carlos", "carlos@loja.com", "Gerente de catálogo");
        CatalogoMain controller = new CatalogoMain(produtoService);
        controller.carregarDadosIniciais();
        controller.executarFluxo(carlos);
    }

    public void carregarDadosIniciais() {
        Categoria informatica = new Categoria(1, "Informática");
        Categoria livros = new Categoria(2, "Livros");
        Categoria cursos = new Categoria(3, "Cursos online");

        produtoService.cadastrar(new Produto(1, "Mouse sem fio", 80.0, 5, informatica));
        produtoService.cadastrar(new Produto(2, "Teclado mecânico", 250.0, 0, informatica));
        produtoService.cadastrar(new ProdutoFisico(3, "Notebook", 3500.0, 2, informatica, 2.5));
        produtoService.cadastrar(new ProdutoFisico(4, "Monitor", 900.0, 3, informatica, 4.0));
        produtoService.cadastrar(new Produto(5, "Livro Clean Code", 120.0, 10, livros));
        produtoService.cadastrar(new ProdutoDigital(6, "Curso Java Online", 199.9, cursos,
                "https://loja.com/download/curso-java"));
    }

    public void executarFluxo(Administrador admin) {
        System.out.println("== 1. Controller: CatalogoMain (ProdutoService) ==");

        System.out.println("Produtos cadastrados: " + produtoService.listarTodos().size());
        System.out.println("Disponíveis: "
                + produtoService.listarDisponiveis().stream().map(Produto::getNome).toList());

        System.out.println("Sem estoque:");
        produtoService.listarSemEstoque().forEach(p -> System.out.println("  * " + p.getNome()));

        System.out.println("Do mais barato ao mais caro:");
        produtoService.listarOrdenadosPorPreco().forEach(p ->
                System.out.println("  " + p.getNome() + " - R$ " + String.format("%.2f", p.getPreco())));

        System.out.println("Por categoria:");
        produtoService.agruparPorCategoria().forEach((cat, lista) ->
                System.out.println("  " + cat + ": " + lista.size() + " produto(s)"));

        System.out.println("Valor total em estoque: R$ "
                + String.format("%.2f", produtoService.calcularValorTotalEstoque()));
        System.out.println("Preço médio: R$ "
                + String.format("%.2f", produtoService.calcularPrecoMedio()));

        System.out.println("Resumos (record ResumoProduto):");
        produtoService.gerarResumos().stream().limit(2)
                .forEach(r -> System.out.println("  " + r));

        // Ação de administrador: reajustar preço e tratar erro de negócio amigavelmente
        try {
            Produto atualizado = produtoService.reajustarPreco(admin, 1, 75.0);
            System.out.println(admin.getNome() + " reajustou " + atualizado.getNome()
                    + " para R$ " + String.format("%.2f", atualizado.getPreco()));
            produtoService.reajustarPreco(admin, 1, -10.0);
        } catch (RegraDeNegocioException e) {
            System.out.println("Aviso na tela: " + e.getMessage());
        }

        // Repor estoque de item zerado (Teclado mecânico, id 2)
        Produto reposto = produtoService.reporEstoque(admin, 2, 4);
        System.out.println(admin.getNome() + " repôs " + reposto.getNome()
                + ". Estoque: " + reposto.getEstoque());
    }
}
