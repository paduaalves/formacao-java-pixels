package br.com.padua;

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
 * LAMBDAS E STREAMS NO E-COMMERCE
 *
 * 1. Interface funcional e lambda: regra de desconto como parâmetro
 * 2. Predicate, Function, Consumer e Supplier
 * 3. Streams: filter, map, sorted, sum, count, groupingBy
 * 4. Enums: StatusPedido no lugar de String e Boolean
 * 5. Java moderno: var, List.of, record, Optional e text block
 * 6. Tudo junto: compra, pagamento e relatório com streams
 * 7. Hands-on: Lambdas nas regras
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

        // Catálogo: a coleção que vamos processar na aula.
        List<Produto> catalogo = new ArrayList<>();
        catalogo.add(mouse);
        catalogo.add(teclado);
        catalogo.add(notebook);
        catalogo.add(monitor);
        catalogo.add(livro);
        catalogo.add(cursoJava);

        // 1. INTERFACE FUNCIONAL E LAMBDA: o comportamento vira PARÂMETRO.
        System.out.println("== 1. Interface funcional e lambda ==");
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

        // 2. AS INTERFACES FUNCIONAIS PRONTAS DO JAVA (pacote java.util.function)
        System.out.println("== 2. Predicate, Function, Consumer e Supplier ==");

        // Predicate<T>: recebe T e responde true/false (método test).
        Predicate<Produto> caro = p -> p.getPreco() > 1000;
        System.out.println("Notebook é caro? " + caro.test(notebook));
        System.out.println("Mouse é caro? " + caro.test(mouse));

        // O método filtrar (no fim desta classe) recebe o Predicate: quem chama
        // diz O QUE filtrar, o método sabe COMO percorrer a lista.
        List<Produto> produtosCaros = filtrar(catalogo, caro);
        System.out.println("Produtos caros: " + produtosCaros.size());

        // Predicates se combinam: negate (não), and (e), or (ou).
        Predicate<Produto> informaticaBarata = caro.negate().and(p -> p.getCategoria() == informatica);
        System.out.print("Informática que não é cara:");
        filtrar(catalogo, informaticaBarata).forEach(p -> System.out.print(" " + p.getNome() + ";"));
        System.out.println();

        // Function<T, R>: recebe T e devolve R (método apply).
        Function<Produto, String> etiqueta = p -> p.getNome() + " - R$ " + String.format("%.2f", p.getPreco());
        System.out.println("Etiqueta: " + etiqueta.apply(mouse));

        // Consumer<T>: recebe T e não devolve nada (método accept).
        Consumer<Produto> exibir = p -> System.out.println("  * " + p.getNome());
        System.out.println("Produtos sem estoque:");
        filtrar(catalogo, p -> !p.temEstoque(1)).forEach(exibir);

        // Supplier<T>: não recebe nada e devolve T (método get).
        Supplier<Cliente> visitante = () -> new Cliente(0, "Visitante", "visitante@loja.com", "0", "-", "00000000000");
        System.out.println("Cliente padrão: " + visitante.get().getNome());

        // Referência de método: atalho para lambdas que só chamam UM método.
        Function<Produto, String> nomeDe = Produto::getNome;
        System.out.println("Referência de método: " + nomeDe.apply(livro));

        // Variável usada dentro da lambda precisa ser "efetivamente final".
        double limite = 500.0;
        Predicate<Produto> acimaDoLimite = p -> p.getPreco() > limite;
        System.out.println("Acima de R$ 500: " + filtrar(catalogo, acimaDoLimite).size() + " produto(s)");

        // 3. STREAMS: o catálogo vira uma esteira de operações.
        System.out.println("== 3. Streams ==");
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

        // 4. ENUMS: uma lista fixa de valores (o status do pedido)
        System.out.println("== 4. Enums ==");

        // Antes: status era String e dois Boolean. Agora: um enum com 3 valores.
        Pedido pedidoAberto = new Pedido(bruno);
        pedidoAberto.adicionarItem(livro, 1);
        Pedido pedidoFechado = new Pedido(bruno);
        pedidoFechado.adicionarItem(livro, 1);
        pedidoFechado.fechar();
        System.out.println("Status do pedido novo: " + pedidoAberto.getStatus());
        System.out.println("Status depois de fechar: " + pedidoFechado.getStatus());

        // == funciona com enum: cada valor existe uma única vez.
        System.out.println("Pedido novo está ABERTO? " + (pedidoAberto.getStatus() == StatusPedido.ABERTO));

        // values(): todos os valores, na ordem em que foram declarados.
        // ordinal(): a posição (começa em 0). Cada valor tem a sua descrição.
        for (StatusPedido s : StatusPedido.values()) {
            System.out.println("  " + s.ordinal() + " - " + s + ": " + s.getDescricao());
        }

        // valueOf: texto -> enum. Texto que não existe lança exceção.
        StatusPedido lido = StatusPedido.valueOf("FECHADO");
        System.out.println("valueOf(\"FECHADO\") = " + lido);
        try {
            StatusPedido.valueOf("ENVIADO");
        } catch (IllegalArgumentException e) {
            System.out.println("Status ENVIADO não existe no enum.");
        }

        // switch com enum: o compilador conhece todos os valores possíveis.
        String aviso = switch (pedidoFechado.getStatus()) {
            case ABERTO -> "Continue comprando.";
            case FECHADO -> "Falta pagar.";
            case PAGO -> "Obrigada pela compra!";
        };
        System.out.println("Aviso ao cliente: " + aviso);

        // enum + stream: quantos pedidos em cada status?
        List<Pedido> todosOsPedidos = List.of(pedidoAberto, pedidoFechado);
        for (StatusPedido s : StatusPedido.values()) {
            long quantidade = todosOsPedidos.stream().filter(p -> p.getStatus() == s).count();
            System.out.println("Pedidos " + s + ": " + quantidade);
        }

        // 5. JAVA MODERNO: var, List.of, record, Optional e text block
        System.out.println("== 5. Java moderno ==");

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

        // 6. TUDO JUNTO: compra, pagamento e relatório
        System.out.println("== 6. Tudo junto ==");
        Pedido pedido = carrinho.finalizarCompra();
        pedido.pagar(new PagamentoPix(ana.getEmail()));
        System.out.println("Status final do pedido de Ana: " + pedido.getStatus());

        List<Pedido> pedidos = List.of(pedido);
        double faturado = pedidos.stream()
                .filter(Pedido::isPago)
                .mapToDouble(Pedido::calcularTotalComFrete)
                .sum();
        System.out.println("Faturado em pedidos pagos (com frete): R$ " + String.format("%.2f", faturado));
        PainelUsuarios.imprimirResumoInstanceof(List.of(ana, bruno, carlos));

        // 7. HANDS-ON: Lambdas nas regras
        System.out.println("== 7. Hands-on: Lambdas nas regras ==");
        Carrinho carrinhoHandson = new Carrinho(ana);
        carrinhoHandson.adicionar(notebook, 1);
        carrinhoHandson.adicionar(mouse, 2);

        // Exercício 1: 20% se subtotal >= R$ 500
        RegraDeDesconto vinteSeMais500 = subtotal -> subtotal >= 500 ? subtotal * 0.20 : 0.0;
        System.out.println("20% se subtotal >= 500: R$ "
                + String.format("%.2f", carrinhoHandson.calcularTotalComRegra(vinteSeMais500)));

        // Exercício 2: R$ 100 de desconto, nunca maior que o subtotal
        RegraDeDesconto cemLimitado = subtotal -> Math.min(100.0, subtotal);
        System.out.println("R$ 100 limitado ao subtotal: R$ "
                + String.format("%.2f", carrinhoHandson.calcularTotalComRegra(cemLimitado)));

        Produto cabo = new Produto(7, "Cabo HDMI", 60.0, 1, informatica);
        Carrinho carrinhoSessenta = new Carrinho(ana);
        carrinhoSessenta.adicionar(cabo, 1);
        System.out.println("R$ 100 em carrinho de R$ 60: R$ "
                + String.format("%.2f", carrinhoSessenta.calcularTotalComRegra(cemLimitado)));

        // Exercício 3: Clientes com @email.com (Predicate + Function + Consumer)
        List<Cliente> clientesHandson = List.of(
                ana,
                new Cliente(2, "Bruno", "bruno@loja.org", "85988888888", "Rua B, 20", "98765432100"),
                new Cliente(3, "Carla", "carla@email.com", "85977777777", "Rua C, 30", "11122233344"));
        Predicate<Cliente> emailValido = c -> c.getEmail().endsWith("@email.com");
        Function<Cliente, String> contato = c -> c.getNome() + " <" + c.getEmail() + ">";
        Consumer<String> imprimirContato = linha -> System.out.println("  " + linha);
        for (Cliente c : clientesHandson) {
            if (emailValido.test(c)) {
                imprimirContato.accept(contato.apply(c));
            }
        }
    }

    // Devolve só os produtos que passam no teste (Predicate). Escrito com for:
    // na parte de Streams veremos que o Java já traz isso pronto (filter).
    private static List<Produto> filtrar(List<Produto> produtos, Predicate<Produto> criterio) {
        List<Produto> resultado = new ArrayList<>();
        for (Produto produto : produtos) {
            if (criterio.test(produto)) {
                resultado.add(produto);
            }
        }
        return resultado;
    }
}
