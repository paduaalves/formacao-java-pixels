package br.com.padua.controller;

import br.com.padua.model.Administrador;
import br.com.padua.service.CarrinhoService;
import br.com.padua.service.PedidoService;
import br.com.padua.service.ProdutoService;
import br.com.padua.service.UsuarioService;

/*
 * PONTO DE ENTRADA INTEGRADO (visão geral das 3 camadas MVC).
 *
 * Cria os serviços UMA vez e entrega para cada controller simulado.
 * Em aula, você também pode rodar CatalogoMain, UsuarioMain e
 * CarrinhoPedidoMain separadamente — exatamente como serão as páginas
 * independentes no JSF.
 */
public class Main {
    public static void main(String[] args) {
        ProdutoService produtoService = new ProdutoService();
        UsuarioService usuarioService = new UsuarioService();
        PedidoService pedidoService = new PedidoService();
        CarrinhoService carrinhoService = new CarrinhoService(pedidoService);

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
