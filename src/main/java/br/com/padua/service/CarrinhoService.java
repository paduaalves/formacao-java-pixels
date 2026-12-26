package br.com.padua.service;

import br.com.padua.exception.DadoInvalidoException;
import br.com.padua.exception.EstoqueInsuficienteException;
import br.com.padua.exception.PedidoInvalidoException;
import br.com.padua.interfaces.Cupom;
import br.com.padua.interfaces.RegraDeDesconto;
import br.com.padua.model.Carrinho;
import br.com.padua.model.Cliente;
import br.com.padua.model.ItemCarrinho;
import br.com.padua.model.Pedido;
import br.com.padua.model.Produto;

/*
 * CAMADA DE SERVIÇO: todas as regras e operações do carrinho de compras.
 *
 * Depende de ProdutoService (estoque e frete) e PedidoService (criação,
 * fechamento e registro do pedido). Carrinho (model) guarda apenas dados.
 */
public class CarrinhoService {

    private final ProdutoService produtoService;
    private final PedidoService pedidoService;

    public CarrinhoService(ProdutoService produtoService, PedidoService pedidoService) {
        this.produtoService = produtoService;
        this.pedidoService = pedidoService;
    }

    public Carrinho criarCarrinho(Cliente cliente) {
        return new Carrinho(cliente);
    }

    private ItemCarrinho buscarItem(Carrinho carrinho, Produto produto) {
        return carrinho.getItens().stream()
                .filter(item -> item.getProduto() == produto)
                .findFirst()
                .orElse(null);
    }

    public void adicionarItem(Carrinho carrinho, Produto produto, Integer quantidade) {
        if (produto == null || quantidade == null || quantidade <= 0) {
            throw new DadoInvalidoException("Produto ou quantidade inválidos.");
        }
        ItemCarrinho existente = buscarItem(carrinho, produto);
        if (existente != null) {
            int totalDesejado = existente.getQuantidade() + quantidade;
            if (!produtoService.temEstoque(produto, totalDesejado)) {
                throw new EstoqueInsuficienteException(produto.getNome(), totalDesejado, produto.getEstoque());
            }
            existente.setQuantidade(totalDesejado);
            return;
        }
        if (!produtoService.temEstoque(produto, quantidade)) {
            throw new EstoqueInsuficienteException(produto.getNome(), quantidade, produto.getEstoque());
        }
        carrinho.getItens().add(new ItemCarrinho(produto, quantidade));
    }

    public void removerItem(Carrinho carrinho, Produto produto) {
        ItemCarrinho item = buscarItem(carrinho, produto);
        if (item == null) {
            throw new DadoInvalidoException("Produto não está no carrinho.");
        }
        carrinho.getItens().remove(item);
    }

    public void alterarQuantidade(Carrinho carrinho, Produto produto, Integer novaQuantidade) {
        ItemCarrinho item = buscarItem(carrinho, produto);
        if (item == null) {
            throw new DadoInvalidoException("Produto não está no carrinho.");
        }
        if (novaQuantidade == null || novaQuantidade < 0) {
            throw new DadoInvalidoException("Quantidade inválida: " + novaQuantidade);
        }
        if (novaQuantidade == 0) {
            removerItem(carrinho, produto);
            return;
        }
        if (!produtoService.temEstoque(produto, novaQuantidade)) {
            throw new EstoqueInsuficienteException(produto.getNome(), novaQuantidade, produto.getEstoque());
        }
        item.setQuantidade(novaQuantidade);
    }

    public void aplicarDesconto(Carrinho carrinho, Double percentual) {
        if (percentual == null || percentual < 0 || percentual > 100) {
            throw new DadoInvalidoException("Desconto inválido: " + percentual + "%");
        }
        carrinho.setPercentualDesconto(percentual);
    }

    public double calcularSubtotal(ItemCarrinho item) {
        // Preço vivo: consulta o preço atual do produto.
        return item.getProduto().getPreco() * item.getQuantidade();
    }

    public Double calcularSubtotal(Carrinho carrinho) {
        return carrinho.getItens().stream()
                .mapToDouble(this::calcularSubtotal)
                .sum();
    }

    public Double calcularTotal(Carrinho carrinho) {
        return calcularSubtotal(carrinho) * (1 - carrinho.getPercentualDesconto() / 100.0);
    }

    public Double calcularFrete(Carrinho carrinho) {
        return carrinho.getItens().stream()
                .mapToDouble(item -> produtoService.calcularFrete(item.getProduto()) * item.getQuantidade())
                .sum();
    }

    public Double calcularTotalComFrete(Carrinho carrinho) {
        return calcularTotal(carrinho) + calcularFrete(carrinho);
    }

    public Double calcularTotalComCupom(Carrinho carrinho, Cupom cupom) {
        Double subtotal = calcularSubtotal(carrinho);
        return subtotal - cupom.calcularDesconto(subtotal);
    }

    public Double calcularTotalComRegra(Carrinho carrinho, RegraDeDesconto regra) {
        Double subtotal = calcularSubtotal(carrinho);
        return subtotal - regra.calcularDesconto(subtotal);
    }

    public Pedido finalizarCompra(Carrinho carrinho) {
        if (carrinho.getItens().isEmpty()) {
            throw new PedidoInvalidoException("Carrinho vazio: nada para finalizar.");
        }
        for (ItemCarrinho item : carrinho.getItens()) {
            if (!produtoService.temEstoque(item.getProduto(), item.getQuantidade())) {
                throw new EstoqueInsuficienteException(
                        item.getProduto().getNome(),
                        item.getQuantidade(),
                        item.getProduto().getEstoque());
            }
        }
        Pedido pedido = new Pedido(carrinho.getCliente());
        for (ItemCarrinho item : carrinho.getItens()) {
            pedidoService.adicionarItem(pedido, item.getProduto(), item.getQuantidade());
        }
        pedidoService.aplicarDesconto(pedido, carrinho.getPercentualDesconto());
        pedidoService.fechar(pedido);
        pedidoService.registrar(pedido);

        carrinho.getItens().clear();
        carrinho.setPercentualDesconto(0.0);
        return pedido;
    }
}
