package br.com.padua;

import br.com.padua.exception.PedidoInvalidoException;
import java.util.ArrayList;
import java.util.List;

/*
 * PEDIDO: o registro da compra fechada.
 *
 * Nasce dentro de Carrinho.finalizarCompra(), recebe os itens, é fechado
 * e a partir daí não muda mais. É a "nota fiscal" da loja.
 *
 * RELACIONAMENTOS
 *
 *   Pedido ---> Cliente         ASSOCIAÇÃO: o cliente existe antes e
 *                               depois do pedido.
 *
 *   Pedido <>--> ItemPedido     COMPOSIÇÃO: os itens nascem aqui dentro
 *                               e só existem por causa deste pedido.
 *
 * IMUTÁVEL DEPOIS DE FECHADO
 *
 * Mexer em um pedido fechado não é um detalhe: é um erro de programação.
 * Por isso adicionarItem e aplicarDesconto LANÇAM UMA EXCEÇÃO em vez de
 * só imprimir uma mensagem. throw interrompe o método na hora, e quem
 * chamou é obrigado a perceber. (Tratamento de exceções em detalhe:
 * aula 27.)
 */
public class Pedido {

    private Cliente cliente;                  // associação
    private List<ItemPedido> itens;           // composição
    private Double percentualDesconto;
    private StatusPedido status;              // ENUM: no lugar de String + dois Boolean

    public Pedido(Cliente cliente) {
        this.cliente = cliente;
        this.itens = new ArrayList<>();
        this.percentualDesconto = 0.0;
        this.status = StatusPedido.ABERTO;
    }

    public Cliente getCliente() {
        return cliente;
    }

    // Fechado = qualquer status depois de ABERTO (um pedido pago continua fechado).
    public Boolean isFechado() {
        return status != StatusPedido.ABERTO;
    }

    public Boolean isPago() {
        return status == StatusPedido.PAGO;
    }

    // Antes devolvia String. Agora devolve o enum: impossível inventar um status.
    public StatusPedido getStatus() {
        return status;
    }

    public Double getPercentualDesconto() {
        return percentualDesconto;
    }

    public List<ItemPedido> getItens() {
        return new ArrayList<>(itens);
    }

    // O ItemPedido é criado aqui dentro: composição.
    public void adicionarItem(Produto produto, Integer quantidade) {
        if (!status.permiteAlteracao()) {
            throw new PedidoInvalidoException("Pedido fechado não pode receber itens.");
        }
        itens.add(new ItemPedido(produto, quantidade));
    }

    public void aplicarDesconto(Double percentual) {
        if (!status.permiteAlteracao()) {
            throw new PedidoInvalidoException("Pedido fechado não pode receber desconto.");
        }
        this.percentualDesconto = percentual;
    }

    // STREAM: mesma ideia do Carrinho (item -> subtotal, e soma).
    public Double calcularSubtotal() {
        return itens.stream()
                .mapToDouble(ItemPedido::getSubtotal)
                .sum();
    }

    public Double calcularTotal() {
        return calcularSubtotal() * (1 - percentualDesconto / 100.0);
    }

    // Frete do pedido: soma o frete de cada produto (polimorfismo, aula 09).
    public Double calcularFrete() {
        return itens.stream()
                .mapToDouble(item -> item.getProduto().calcularFrete() * item.getQuantidade())
                .sum();
    }

    public Double calcularTotalComFrete() {
        return calcularTotal() + calcularFrete();
    }

    /*
     * PAGAR: o Pedido só conhece o CONTRATO Pagamento.
     * Se a forma de pagamento recusar, lança PagamentoRecusadoException:
     * a linha "this.status = PAGO" nem chega a rodar e o pedido continua FECHADO.
     */
    public void pagar(Pagamento pagamento) {
        if (status == StatusPedido.ABERTO) {
            throw new PedidoInvalidoException("Feche o pedido antes de pagar.");
        }
        if (status == StatusPedido.PAGO) {
            throw new PedidoInvalidoException("Pedido já está pago.");
        }
        Double valorFinal = pagamento.calcularValorFinal(calcularTotalComFrete());
        System.out.println("Pagando com " + pagamento.getNome() + ": R$ " + String.format("%.2f", valorFinal));
        pagamento.processar(valorFinal);
        this.status = StatusPedido.PAGO;
        System.out.println("Pedido de " + cliente.getNome() + " PAGO.");
    }

    // Fechar: baixa o estoque de cada produto e trava o pedido.
    public void fechar() {
        if (isFechado()) {
            throw new PedidoInvalidoException("Pedido já está fechado.");
        }
        if (itens.isEmpty()) {
            throw new PedidoInvalidoException("Pedido sem itens não pode ser fechado.");
        }
        for (ItemPedido item : itens) {
            // O Pedido PEDE ao Produto. A regra de estoque mora no Produto.
            item.getProduto().baixarEstoque(item.getQuantidade());
        }
        this.status = StatusPedido.FECHADO;
        System.out.println("Pedido de " + cliente.getNome() + " fechado. Total: R$ " + String.format("%.2f", calcularTotal()));
    }

    public void imprimirResumo() {
        System.out.println("===== Pedido de " + cliente.getNome() + " (" + getStatus() + ") =====");
        for (ItemPedido item : itens) {
            System.out.println(item.getQuantidade() + "x " + item.getProduto().getNome()
                    + " [" + item.getProduto().getCategoria().getNome() + "]"
                    + " R$ " + String.format("%.2f", item.getPrecoUnitario())
                    + " = R$ " + String.format("%.2f", item.getSubtotal()));
        }
        System.out.println("Subtotal: R$ " + String.format("%.2f", calcularSubtotal())
                + " | Desconto: " + percentualDesconto + "%"
                + " | Total: R$ " + String.format("%.2f", calcularTotal()));
    }
}
