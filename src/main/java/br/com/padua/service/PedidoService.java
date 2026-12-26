package br.com.padua.service;

import br.com.padua.enums.StatusPedido;
import br.com.padua.exception.DadoInvalidoException;
import br.com.padua.exception.PedidoInvalidoException;
import br.com.padua.interfaces.Pagamento;
import br.com.padua.model.Cliente;
import br.com.padua.model.ItemPedido;
import br.com.padua.model.Pedido;
import br.com.padua.model.Produto;
import br.com.padua.model.ProdutoDigital;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/*
 * CAMADA DE SERVIÇO: ciclo de vida, cálculos, pagamento e relatórios de pedidos.
 *
 * Depende de ProdutoService para baixar estoque e calcular frete.
 * Pedido (model) fica apenas com atributos, getters e setters.
 */
public class PedidoService {

    private final ProdutoService produtoService;
    private final List<Pedido> pedidos = new ArrayList<>();

    public PedidoService(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    public void registrar(Pedido pedido) {
        if (pedido == null) {
            throw new DadoInvalidoException("Pedido não pode ser nulo.");
        }
        pedidos.add(pedido);
    }

    public List<Pedido> listarTodos() {
        return new ArrayList<>(pedidos);
    }

    public List<Pedido> listarPorCliente(Cliente cliente) {
        return pedidos.stream()
                .filter(p -> p.getCliente() == cliente)
                .toList();
    }

    public boolean permiteAlteracao(Pedido pedido) {
        return pedido.getStatus() == StatusPedido.ABERTO;
    }

    public boolean isFechado(Pedido pedido) {
        return pedido.getStatus() != StatusPedido.ABERTO;
    }

    public boolean isPago(Pedido pedido) {
        return pedido.getStatus() == StatusPedido.PAGO;
    }

    public void adicionarItem(Pedido pedido, Produto produto, Integer quantidade) {
        if (!permiteAlteracao(pedido)) {
            throw new PedidoInvalidoException("Pedido fechado não pode receber itens.");
        }
        // Copia o preço atual (foto do preço no momento da compra).
        pedido.getItens().add(new ItemPedido(produto, quantidade, produto.getPreco()));
    }

    public void aplicarDesconto(Pedido pedido, Double percentual) {
        if (!permiteAlteracao(pedido)) {
            throw new PedidoInvalidoException("Pedido fechado não pode receber desconto.");
        }
        pedido.setPercentualDesconto(percentual);
    }

    public double calcularSubtotal(ItemPedido item) {
        return item.getPrecoUnitario() * item.getQuantidade();
    }

    public double calcularSubtotal(Pedido pedido) {
        return pedido.getItens().stream()
                .mapToDouble(this::calcularSubtotal)
                .sum();
    }

    public double calcularTotal(Pedido pedido) {
        return calcularSubtotal(pedido) * (1 - pedido.getPercentualDesconto() / 100.0);
    }

    public double calcularFrete(Pedido pedido) {
        return pedido.getItens().stream()
                .mapToDouble(item -> produtoService.calcularFrete(item.getProduto()) * item.getQuantidade())
                .sum();
    }

    public double calcularTotalComFrete(Pedido pedido) {
        return calcularTotal(pedido) + calcularFrete(pedido);
    }

    public void fechar(Pedido pedido) {
        if (isFechado(pedido)) {
            throw new PedidoInvalidoException("Pedido já está fechado.");
        }
        if (pedido.getItens().isEmpty()) {
            throw new PedidoInvalidoException("Pedido sem itens não pode ser fechado.");
        }
        for (ItemPedido item : pedido.getItens()) {
            produtoService.baixarEstoque(item.getProduto(), item.getQuantidade());
        }
        pedido.setStatus(StatusPedido.FECHADO);
    }

    public String pagar(Pedido pedido, Pagamento pagamento) {
        if (pedido.getStatus() == StatusPedido.ABERTO) {
            throw new PedidoInvalidoException("Feche o pedido antes de pagar.");
        }
        if (pedido.getStatus() == StatusPedido.PAGO) {
            throw new PedidoInvalidoException("Pedido já está pago.");
        }
        Double valorFinal = pagamento.calcularValorFinal(calcularTotalComFrete(pedido));
        String comprovante = pagamento.processar(valorFinal);
        pedido.setStatus(StatusPedido.PAGO);
        return comprovante;
    }

    public Map<StatusPedido, Long> contarPorStatus() {
        Map<StatusPedido, Long> contagem = new EnumMap<>(StatusPedido.class);
        for (StatusPedido status : StatusPedido.values()) {
            long quantidade = pedidos.stream()
                    .filter(p -> p.getStatus() == status)
                    .count();
            contagem.put(status, quantidade);
        }
        return contagem;
    }

    public double calcularFaturamento() {
        return pedidos.stream()
                .filter(this::isPago)
                .mapToDouble(this::calcularTotalComFrete)
                .sum();
    }

    public List<String> linksDownloadLiberados(Pedido pedido) {
        List<String> links = new ArrayList<>();
        for (ItemPedido item : pedido.getItens()) {
            if (item.getProduto() instanceof ProdutoDigital digital) {
                links.add(digital.getNome() + ": " + digital.getLinkDownload());
            }
        }
        return links;
    }
}
