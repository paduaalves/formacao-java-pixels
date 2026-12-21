package br.com.padua;

import br.com.padua.exception.DadoInvalidoException;
import br.com.padua.exception.RecursoNaoEncontradoException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/*
 * GENERICS, LAMBDAS E STREAMS NO E-COMMERCE
 *
 * 1. Generics: uma classe, vários tipos (Caixa<T>)
 * 2. Repositorio<T>: o "armário" genérico de produtos e clientes
 * 3. Interface funcional e lambda: regra de desconto como parâmetro
 * 4. Predicate, Function, Consumer e Supplier
 * 5. Streams: filter, map, sorted, sum, count, groupingBy
 * 6. Java moderno: var, List.of, record, Optional e text block
 * 7. Tudo junto: compra, pagamento e relatório com streams
 */
public class Main {
    public static void main(String[] args) {

        // ---------- Dados do e-commerce ----------
        Categoria informatica = new Categoria(1, "Informática");
        Categoria livros = new Categoria(2, "Livros");
        Categoria cursos = new Categoria(3, "Cursos online");

        Produto mouse = new Produto(1, "Mouse sem fio", 80.0, 5, informatica);
        Produto teclado = new Produto(2, "Teclado mecânico", 250.0, 0, informatica);
        ProdutoFisico notebook = new ProdutoFisico(3, "Notebook", 3500.0, 2, informatica, 2.5);
        ProdutoFisico monitor = new ProdutoFisico(4, "Monitor", 900.0, 3, informatica, 4.0);
        Produto livro = new Produto(5, "Livro Clean Code", 120.0, 10, livros);
        ProdutoDigital cursoJava = new ProdutoDigital(6, "Curso Java Online", 199.9, cursos, "https://loja.com/download/curso-java");

        Cliente ana = new Cliente(1, "Ana", "ana@email.com", "85999999999", "Rua A, 10", "12345678900");
        Cliente bruno = new Cliente(2, "Bruno", "bruno@email.com", "85988888888", "Rua B, 20", "98765432100");
        Administrador carlos = new Administrador(3, "Carlos", "carlos@loja.com", "Gerente de catálogo");

        // 1. GENERICS: UMA classe, vários tipos. O T é escolhido por quem usa.
        System.out.println("== 1. Generics: Caixa<T> ==");
        Caixa<String> caixaTexto = new Caixa<>();
        caixaTexto.guardar("Mouse sem fio");
        String texto = caixaTexto.pegar();                 // sem cast!
        System.out.println("Caixa de texto: " + texto);

        Caixa<Produto> caixaProduto = new Caixa<>();
        caixaProduto.guardar(notebook);
        System.out.println("Caixa de produto: " + caixaProduto.pegar().getNome());
        // caixaProduto.guardar("qualquer texto");         // NÃO COMPILA: o erro aparece na hora

        // Sem generics (lista de Object), o erro só aparece com o programa rodando.
        List<Object> mistura = new ArrayList<>();
        mistura.add("Mouse sem fio");
        mistura.add(80.0);
        try {
            String nome = (String) mistura.get(1);         // era um Double!
            System.out.println(nome);
        } catch (ClassCastException e) {
            System.out.println("Sem generics, o erro só aparece rodando: ClassCastException.");
        }

        // 2. REPOSITÓRIO GENÉRICO: Repositorio<T extends Identificavel>
        System.out.println("== 2. Repositorio<T> ==");
        Repositorio<Produto> produtos = new Repositorio<>("Produto");
        produtos.salvar(mouse);
        produtos.salvar(teclado);
        produtos.salvar(notebook);
        produtos.salvar(monitor);
        produtos.salvar(livro);
        produtos.salvar(cursoJava);
        System.out.println("Produtos salvos: " + produtos.quantidade());

        Repositorio<Cliente> clientes = new Repositorio<>("Cliente");
        clientes.salvar(ana);
        clientes.salvar(bruno);
        System.out.println("Cliente de id 2: " + clientes.buscarPorId(2).getNome());

        try {
            clientes.salvar(new Cliente(1, "Outra Ana", "outra@email.com", "85977777777", "Rua C, 30", "11122233344"));
        } catch (DadoInvalidoException e) {
            System.out.println("Erro capturado: " + e.getMessage());
        }
        try {
            produtos.buscarPorId(99);
        } catch (RecursoNaoEncontradoException e) {
            System.out.println("Erro capturado: " + e.getMessage());
        }

        // 3. INTERFACE FUNCIONAL E LAMBDA: o comportamento vira PARÂMETRO.
        System.out.println("== 3. Interface funcional e lambda ==");
        Carrinho carrinho = new Carrinho(ana);
        carrinho.adicionar(notebook, 1);
        carrinho.adicionar(mouse, 2);
        System.out.println("Subtotal do carrinho: R$ " + String.format("%.2f", carrinho.calcularSubtotal()));

        // (a) Classe anônima: o jeito antigo, cheio de "barulho".
        RegraDeDesconto dezPorCentoAntigo = new RegraDeDesconto() {
            @Override
            public Double calcularDesconto(Double subtotal) {
                return subtotal * 0.10;
            }
        };
        // (b) Lambda completa: parâmetros -> corpo.
        RegraDeDesconto dezPorCentoCompleta = (Double subtotal) -> {
            return subtotal * 0.10;
        };
        // (c) Lambda enxuta: o compilador já sabe os tipos.
        RegraDeDesconto dezPorCento = subtotal -> subtotal * 0.10;

        System.out.println("Anônima: R$ " + String.format("%.2f", carrinho.calcularTotalComRegra(dezPorCentoAntigo)));
        System.out.println("Lambda completa: R$ " + String.format("%.2f", carrinho.calcularTotalComRegra(dezPorCentoCompleta)));
        System.out.println("Lambda enxuta: R$ " + String.format("%.2f", carrinho.calcularTotalComRegra(dezPorCento)));

        RegraDeDesconto cinquentaReais = subtotal -> 50.0;
        RegraDeDesconto acimaDeMil = subtotal -> subtotal > 1000 ? subtotal * 0.15 : 0.0;
        System.out.println("R$ 50 fixos: R$ " + String.format("%.2f", carrinho.calcularTotalComRegra(cinquentaReais)));
        System.out.println("15% acima de R$ 1000: R$ " + String.format("%.2f", carrinho.calcularTotalComRegra(acimaDeMil)));
        // Lambda direto na chamada, sem nem guardar numa variável:
        System.out.println("5% direto na chamada: R$ "
                + String.format("%.2f", carrinho.calcularTotalComRegra(subtotal -> subtotal * 0.05)));

        // 4. AS INTERFACES FUNCIONAIS PRONTAS DO JAVA (pacote java.util.function)
        System.out.println("== 4. Predicate, Function, Consumer e Supplier ==");

        // Predicate<T>: recebe T e responde true/false (método test).
        Predicate<Produto> caro = p -> p.getPreco() > 1000;
        System.out.println("Notebook é caro? " + caro.test(notebook));
        System.out.println("Mouse é caro? " + caro.test(mouse));

        // O Repositorio<T> recebe o Predicate: generics + lambda trabalhando juntos.
        List<Produto> produtosCaros = produtos.filtrar(caro);
        System.out.println("Produtos caros: " + produtosCaros.size());

        // Predicates se combinam: negate (não), and (e), or (ou).
        Predicate<Produto> informaticaBarata = caro.negate().and(p -> p.getCategoria() == informatica);
        System.out.print("Informática que não é cara:");
        produtos.filtrar(informaticaBarata).forEach(p -> System.out.print(" " + p.getNome() + ";"));
        System.out.println();

        // Function<T, R>: recebe T e devolve R (método apply).
        Function<Produto, String> etiqueta = p -> p.getNome() + " - R$ " + String.format("%.2f", p.getPreco());
        System.out.println("Etiqueta: " + etiqueta.apply(mouse));

        // Consumer<T>: recebe T e não devolve nada (método accept).
        Consumer<Produto> exibir = p -> System.out.println("  * " + p.getNome());
        System.out.println("Produtos sem estoque:");
        produtos.filtrar(p -> !p.temEstoque(1)).forEach(exibir);

        // Supplier<T>: não recebe nada e devolve T (método get).
        Supplier<Cliente> visitante = () -> new Cliente(0, "Visitante", "visitante@loja.com", "0", "-", "00000000000");
        System.out.println("Cliente padrão: " + visitante.get().getNome());

        // Referência de método: atalho para lambdas que só chamam UM método.
        Function<Produto, String> nomeDe = Produto::getNome;
        System.out.println("Referência de método: " + nomeDe.apply(livro));

        // Variável usada dentro da lambda precisa ser "efetivamente final".
        double limite = 500.0;
        Predicate<Produto> acimaDoLimite = p -> p.getPreco() > limite;
        System.out.println("Acima de R$ 500: " + produtos.filtrar(acimaDoLimite).size() + " produto(s)");

        // 5. STREAMS: o catálogo vira uma esteira de operações.
        System.out.println("== 5. Streams ==");
        List<Produto> catalogo = produtos.listarTodos();

        // filter + map + toList: "do catálogo, só os disponíveis, pegando o nome"
        List<String> disponiveis = catalogo.stream()
                .filter(p -> p.temEstoque(1))
                .map(Produto::getNome)
                .toList();
        System.out.println("Disponíveis: " + disponiveis);

        // sorted + Comparator: ordenar por preço (do mais barato ao mais caro)
        System.out.println("Do mais barato ao mais caro:");
        catalogo.stream()
                .sorted(Comparator.comparing(Produto::getPreco))
                .map(etiqueta)
                .forEach(linha -> System.out.println("  " + linha));

        // mapToDouble + sum: valor total do estoque (preço x quantidade)
        double valorEstoque = catalogo.stream()
                .mapToDouble(p -> p.getPreco() * p.getEstoque())
                .sum();
        System.out.println("Valor em estoque: R$ " + String.format("%.2f", valorEstoque));

        // average, count, anyMatch, allMatch
        double media = catalogo.stream().mapToDouble(Produto::getPreco).average().orElse(0.0);
        long fisicos = catalogo.stream().filter(p -> p instanceof ProdutoFisico).count();
        boolean temCaro = catalogo.stream().anyMatch(p -> p.getPreco() > 3000);
        boolean todosAcimaDeCem = catalogo.stream().allMatch(p -> p.getPreco() > 100);
        System.out.println("Preço médio: R$ " + String.format("%.2f", media));
        System.out.println("Produtos físicos: " + fisicos);
        System.out.println("Algum acima de R$ 3000? " + temCaro);
        System.out.println("Todos acima de R$ 100? " + todosAcimaDeCem);

        // groupingBy: agrupar por categoria (TreeMap só para imprimir em ordem alfabética)
        Map<String, List<Produto>> porCategoria = new TreeMap<>(
                catalogo.stream().collect(Collectors.groupingBy(p -> p.getCategoria().getNome())));
        porCategoria.forEach((categoria, lista) ->
                System.out.println(categoria + ": " + lista.size() + " produto(s)"));

        // Carrinho e Pedido agora somam com stream (antes era for).
        System.out.println("Carrinho com stream: subtotal R$ " + String.format("%.2f", carrinho.calcularSubtotal())
                + " | frete R$ " + String.format("%.2f", carrinho.calcularFrete()));

        // 6. JAVA MODERNO: var, List.of, record, Optional e text block
        System.out.println("== 6. Java moderno ==");

        // var: o compilador descobre o tipo (continua tipado, só não precisa repetir)
        var codigoCupom = "PIXELS10";
        var formasDePagamento = List.of("Pix", "Cartão", "Boleto");
        System.out.println("Cupom " + codigoCupom + " | formas: " + formasDePagamento);

        // List.of cria lista IMUTÁVEL: não aceita add.
        try {
            formasDePagamento.add("Vale-presente");
        } catch (UnsupportedOperationException e) {
            System.out.println("List.of é imutável: não aceita add.");
        }

        // record: classe de dados em uma linha, com toString pronto
        var resumos = catalogo.stream()
                .map(p -> new ResumoProduto(p.getNome(), p.getCategoria().getNome(), p.getPreco()))
                .toList();
        resumos.stream().limit(2).forEach(System.out::println);

        // Optional: "pode ter valor ou não", sem null
        Optional<Produto> maisCaro = catalogo.stream().max(Comparator.comparing(Produto::getPreco));
        maisCaro.ifPresent(p -> System.out.println("Mais caro: " + p.getNome()));
        Optional<Produto> acimaDeDezMil = catalogo.stream().filter(p -> p.getPreco() > 10_000).findFirst();
        System.out.println("Algum acima de R$ 10 mil? " + acimaDeDezMil.isPresent());
        System.out.println("Resultado: " + acimaDeDezMil.map(Produto::getNome).orElse("nenhum produto"));

        // text block: texto de várias linhas com """
        String recibo = """
                ===== Recibo =====
                Cliente: %s
                Itens: %d
                Total: R$ %.2f
                ==================
                """.formatted(ana.getNome(), carrinho.getItens().size(), carrinho.calcularTotal());
        System.out.print(recibo);

        // 7. TUDO JUNTO: compra, pagamento e relatório
        System.out.println("== 7. Tudo junto ==");
        Pedido pedido = carrinho.finalizarCompra();
        pedido.pagar(new PagamentoPix(ana.getEmail()));

        List<Pedido> pedidos = List.of(pedido);
        double faturado = pedidos.stream()
                .filter(Pedido::isPago)
                .mapToDouble(Pedido::calcularTotalComFrete)
                .sum();
        System.out.println("Faturado em pedidos pagos (com frete): R$ " + String.format("%.2f", faturado));
        PainelUsuarios.imprimirResumoInstanceof(List.of(ana, bruno, carlos));
    }
}
