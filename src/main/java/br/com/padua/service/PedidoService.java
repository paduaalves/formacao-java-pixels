package br.com.padua.service;

import br.com.padua.exception.DadoInvalidoException;
import br.com.padua.model.Cliente;
import br.com.padua.model.ItemPedido;
import br.com.padua.model.Pagamento;
import br.com.padua.model.Pedido;
import br.com.padua.model.ProdutoDigital;
import br.com.padua.model.StatusPedido;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/*
 * CAMADA DE SERVIÇO: registro, pagamento e relatórios de pedidos.
 *
 * Guarda os pedidos em memória e concentra as consultas com Stream e enum.
 * Nenhuma linha de System.out aqui: devolve comprovantes, listas e totais.
 */
public class PedidoService {

    private final List<Pedido> pedidos = new ArrayList<>();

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

    public String pagar(Pedido pedido, Pagamento pagamento) {
        return pedido.pagar(pagamento);
    }

    // EnumMap mantém a ordem natural do enum: ABERTO, FECHADO, PAGO.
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
                .filter(Pedido::isPago)
                .mapToDouble(Pedido::calcularTotalComFrete)
                .sum();
    }

    // Em vez de ProdutoDigital imprimir no console, o serviço devolve os links.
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
