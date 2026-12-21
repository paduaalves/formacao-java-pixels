package br.com.padua;

import br.com.padua.exception.DadoInvalidoException;
import br.com.padua.exception.EstoqueInsuficienteException;
import br.com.padua.exception.PedidoInvalidoException;
import java.util.ArrayList;
import java.util.List;

/*
 * CARRINHO (versão da aula 07)
 *
 * É a etapa INTERMEDIÁRIA da compra: o cliente escolhe, muda de ideia,
 * aumenta, diminui, tira. Tudo aqui é mutável. Quando ele decide comprar,
 * finalizarCompra() transforma o carrinho em um Pedido fechado.
 *
 * RELACIONAMENTOS
 *
 *   Carrinho ---> Cliente          ASSOCIAÇÃO: o cliente existe antes e
 *                                  depois do carrinho. Só guardamos a referência.
 *
 *   Carrinho <>--> ItemCarrinho    COMPOSIÇÃO: os itens nascem aqui dentro
 *                                  (new ItemCarrinho em adicionar) e só
 *                                  existem por causa deste carrinho.
 *
 * O QUE MUDOU EM RELAÇÃO À AULA 05
 *
 * 1. A lista guarda ItemCarrinho (produto + quantidade), não Produto solto.
 *    Agora dá para comprar 2 mouses.
 * 2. O desconto fica no CARRINHO (percentualDesconto) e é aplicado sobre
 *    o total. O Produto não é alterado. Na aula 05, o desconto do carrinho
 *    mudava o preço do catálogo para todo mundo.
 */
public class Carrinho {

    private Cliente cliente;                 // associação
    private List<ItemCarrinho> itens;        // composição
    private Double percentualDesconto;

    public Carrinho(Cliente cliente) {
        this.cliente = cliente;
        this.itens = new ArrayList<>();      // sem isto, itens seria null
        this.percentualDesconto = 0.0;
    }

    public Cliente getCliente() {
        return cliente;
    }

    // Cópia da lista: de fora dá para ler, mas não para burlar adicionar.
    public List<ItemCarrinho> getItens() {
        return new ArrayList<>(itens);
    }

    public Double getPercentualDesconto() {
        return percentualDesconto;
    }

    // Procura o item de um produto. Devolve null se não encontrar.
    // STREAM: filtra os itens e pega o primeiro que combinar.
    // (== compara referências: é o MESMO objeto Produto?)
    private ItemCarrinho buscarItem(Produto produto) {
        return itens.stream()
                .filter(item -> item.getProduto() == produto)
                .findFirst()
                .orElse(null);
    }

    /*
     * ADICIONAR: quem chama informa Produto e quantidade.
     * O ItemCarrinho é criado AQUI dentro. Isso é a composição no código.
     */
    public void adicionar(Produto produto, Integer quantidade) {
        if (produto == null || quantidade == null || quantidade <= 0) {
            throw new DadoInvalidoException("Produto ou quantidade inválidos.");
        }
        ItemCarrinho existente = buscarItem(produto);
        if (existente != null) {
            Integer totalDesejado = existente.getQuantidade() + quantidade;
            if (!produto.temEstoque(totalDesejado)) {
                throw new EstoqueInsuficienteException(produto.getNome(), totalDesejado, produto.getEstoque());
            }
            existente.aumentarQuantidade(quantidade);
            System.out.println("+" + quantidade + " " + produto.getNome() + " (agora " + existente.getQuantidade() + ")");
            return;
        }
        if (!produto.temEstoque(quantidade)) {
            throw new EstoqueInsuficienteException(produto.getNome(), quantidade, produto.getEstoque());
        }
        itens.add(new ItemCarrinho(produto, quantidade));
        System.out.println(quantidade + "x " + produto.getNome() + " entrou no carrinho de " + cliente.getNome() + ".");
    }

    public void remover(Produto produto) {
        ItemCarrinho item = buscarItem(produto);
        if (item == null) {
            throw new DadoInvalidoException("Produto não está no carrinho.");
        }
        itens.remove(item);   // fora de qualquer for-each
        System.out.println(produto.getNome() + " saiu do carrinho.");
    }

    // Quantidade 0 significa "tirar do carrinho".
    public void alterarQuantidade(Produto produto, Integer novaQuantidade) {
        ItemCarrinho item = buscarItem(produto);
        if (item == null) {
            throw new DadoInvalidoException("Produto não está no carrinho.");
        }
        if (novaQuantidade == null || novaQuantidade < 0) {
            throw new DadoInvalidoException("Quantidade inválida: " + novaQuantidade);
        }
        if (novaQuantidade == 0) {
            remover(produto);
            return;
        }
        if (!produto.temEstoque(novaQuantidade)) {
            throw new EstoqueInsuficienteException(produto.getNome(), novaQuantidade, produto.getEstoque());
        }
        item.definirQuantidade(novaQuantidade);
        System.out.println(produto.getNome() + " agora com " + novaQuantidade + " unidade(s).");
    }

    // Desconto do CARRINHO: não mexe no Produto.
    public void aplicarDesconto(Double percentual) {
        if (percentual == null || percentual < 0 || percentual > 100) {
            throw new DadoInvalidoException("Desconto inválido: " + percentual + "%");
        }
        this.percentualDesconto = percentual;
        System.out.println("Desconto de " + percentual + "% aplicado ao carrinho.");
    }

    // Soma dos subtotais com o preço ATUAL de cada produto.
    // STREAM: transforma cada item no seu subtotal e soma tudo.
    public Double calcularSubtotal() {
        return itens.stream()
                .mapToDouble(ItemCarrinho::getSubtotal)
                .sum();
    }

    public Double calcularTotal() {
        return calcularSubtotal() * (1 - percentualDesconto / 100.0);
    }

    // DESAFIO (slide 25): o carrinho só conhece o contrato Cupom.
    public Double calcularTotalComCupom(Cupom cupom) {
        Double subtotal = calcularSubtotal();
        return subtotal - cupom.calcularDesconto(subtotal);
    }

    /*
     * LAMBDA (aula de hoje): a regra de desconto chega como PARÂMETRO.
     * O carrinho só conhece a interface funcional RegraDeDesconto;
     * quem chama escreve a regra na hora, sem criar uma classe nova.
     * Mesma ideia do Cupom (aula 09), com muito menos código.
     */
    public Double calcularTotalComRegra(RegraDeDesconto regra) {
        Double subtotal = calcularSubtotal();
        return subtotal - regra.calcularDesconto(subtotal);
    }

    /*
     * FRETE (aula 09): o carrinho NÃO pergunta se o produto é físico ou
     * digital. Chama calcularFrete() em cada produto e o Java executa a
     * versão do objeto de verdade (POLIMORFISMO). Produto novo no futuro?
     * Esta conta não muda. Regra didática: frete por unidade.
     */
    public Double calcularFrete() {
        return itens.stream()
                .mapToDouble(item -> item.getProduto().calcularFrete() * item.getQuantidade())
                .sum();
    }

    public Double calcularTotalComFrete() {
        return calcularTotal() + calcularFrete();
    }

    /*
     * FINALIZAR A COMPRA: a ponte entre Carrinho e Pedido.
     *
     * 1. Recusa carrinho vazio.
     * 2. Confere o estoque de novo (pode ter mudado desde que o item entrou).
     * 3. Cria o Pedido do mesmo cliente.
     * 4. Copia cada ItemCarrinho como ItemPedido. O ItemPedido tira a
     *    "foto" do preço deste momento.
     * 5. Leva o desconto e fecha o pedido (baixa estoque e trava).
     * 6. Esvazia o carrinho e devolve o Pedido para quem chamou.
     */
    public Pedido finalizarCompra() {
        if (itens.isEmpty()) {
            throw new PedidoInvalidoException("Carrinho vazio: nada para finalizar.");
        }
        for (ItemCarrinho item : itens) {
            if (!item.getProduto().temEstoque(item.getQuantidade())) {
                throw new EstoqueInsuficienteException(
                        item.getProduto().getNome(), item.getQuantidade(), item.getProduto().getEstoque());
            }
        }
        Pedido pedido = new Pedido(cliente);
        for (ItemCarrinho item : itens) {
            pedido.adicionarItem(item.getProduto(), item.getQuantidade());
        }
        pedido.aplicarDesconto(percentualDesconto);
        pedido.fechar();

        itens.clear();
        percentualDesconto = 0.0;
        System.out.println("Compra finalizada. O carrinho de " + cliente.getNome() + " está vazio de novo.");
        return pedido;
    }

    public void imprimirResumo() {
        System.out.println("----- Carrinho de " + cliente.getNome() + " -----");
        if (itens.isEmpty()) {
            System.out.println("(vazio)");
        }
        for (ItemCarrinho item : itens) {
            System.out.println(item.getQuantidade() + "x " + item.getProduto().getNome()
                    + " [" + item.getProduto().getCategoria().getNome() + "]"
                    + " R$ " + String.format("%.2f", item.getProduto().getPreco())
                    + " = R$ " + String.format("%.2f", item.getSubtotal()));
        }
        System.out.println("Subtotal: R$ " + String.format("%.2f", calcularSubtotal())
                + " | Desconto: " + percentualDesconto + "%"
                + " | Total: R$ " + String.format("%.2f", calcularTotal()));
    }
}
