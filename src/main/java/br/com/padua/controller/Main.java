package br.com.padua.controller;

import br.com.padua.model.Administrador;
import br.com.padua.service.CarrinhoService;
import br.com.padua.service.PedidoService;
import br.com.padua.service.ProdutoService;
import br.com.padua.service.UsuarioService;

/*
 * PONTO DE ENTRADA INTEGRADO (visão geral das camadas MVC + Service).
 *
 * Cria os serviços UMA vez, liga as dependências entre eles e entrega aos
 * controllers simulados (*Main).
 */
public class Main {
    public static void main(String[] args) {
        ProdutoService produtoService = new ProdutoService();
        UsuarioService usuarioService = new UsuarioService();
        PedidoService pedidoService = new PedidoService(produtoService);
        CarrinhoService carrinhoService = new CarrinhoService(produtoService, pedidoService);

        CatalogoMain catalogoMain = new CatalogoMain(produtoService);
        UsuarioMain usuarioMain = new UsuarioMain(usuarioService);
        CarrinhoPedidoMain carrinhoPedidoMain = new CarrinhoPedidoMain(
                produtoService, usuarioService, pedidoService, carrinhoService);

        catalogoMain.carregarDadosIniciais();
        usuarioMain.carregarDadosIniciais();

        Administrador admin = (Administrador) usuarioService
                .buscarPorEmail("carlos@loja.com")
                .orElseThrow();

        catalogoMain.executarFluxo(admin);
        usuarioMain.executarFluxo();
        carrinhoPedidoMain.executarFluxo();
    }
}
