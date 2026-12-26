package br.com.padua.service;

import br.com.padua.model.Carrinho;
import br.com.padua.model.Cliente;
import br.com.padua.model.Cupom;
import br.com.padua.model.Pedido;
import br.com.padua.model.Produto;
import br.com.padua.model.RegraDeDesconto;

/*
 * CAMADA DE SERVIÇO: coordena as operações do carrinho e a finalização da compra.
 *
 * Recebe PedidoService no construtor: um serviço pode depender de outro serviço
 * para concluir um caso de uso (finalizar carrinho -> criar e registrar pedido).
 * Mais adiante, o Spring/JSF fará essa ligação automaticamente.
 */
public class CarrinhoService {

    private final PedidoService pedidoService;

    public CarrinhoService(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    public Carrinho criarCarrinho(Cliente cliente) {
        return new Carrinho(cliente);
    }

    public void adicionarItem(Carrinho carrinho, Produto produto, Integer quantidade) {
        carrinho.adicionar(produto, quantidade);
    }

    public void removerItem(Carrinho carrinho, Produto produto) {
        carrinho.remover(produto);
    }

    public void alterarQuantidade(Carrinho carrinho, Produto produto, Integer novaQuantidade) {
        carrinho.alterarQuantidade(produto, novaQuantidade);
    }

    public void aplicarDesconto(Carrinho carrinho, Double percentual) {
        carrinho.aplicarDesconto(percentual);
    }

    public Double calcularSubtotal(Carrinho carrinho) {
        return carrinho.calcularSubtotal();
    }

    public Double calcularFrete(Carrinho carrinho) {
        return carrinho.calcularFrete();
    }

    public Double calcularTotalComFrete(Carrinho carrinho) {
        return carrinho.calcularTotalComFrete();
    }

    public Double calcularTotalComCupom(Carrinho carrinho, Cupom cupom) {
        return carrinho.calcularTotalComCupom(cupom);
    }

    public Double calcularTotalComRegra(Carrinho carrinho, RegraDeDesconto regra) {
        return carrinho.calcularTotalComRegra(regra);
    }

    public Pedido finalizarCompra(Carrinho carrinho) {
        Pedido pedido = carrinho.finalizarCompra();
        pedidoService.registrar(pedido);
        return pedido;
    }
}
