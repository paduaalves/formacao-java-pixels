package br.com.padua.controller;

import br.com.padua.exception.RegraDeNegocioException;
import br.com.padua.model.Administrador;
import br.com.padua.model.Carrinho;
import br.com.padua.model.Cliente;
import br.com.padua.model.CupomPercentual;
import br.com.padua.model.ItemCarrinho;
import br.com.padua.model.PagamentoPix;
import br.com.padua.model.Pedido;
import br.com.padua.model.Produto;
import br.com.padua.model.RegraDeDesconto;
import br.com.padua.service.CarrinhoService;
import br.com.padua.service.PedidoService;
import br.com.padua.service.ProdutoService;
import br.com.padua.service.UsuarioService;

/*
 * SIMULAÇÃO DE CONTROLLER (futuro CarrinhoBean / PedidoBean do JSF).
 *
 * Coordena o fluxo de compra usando apenas os serviços:
 *   - CarrinhoService  (montagem, descontos/lambdas e finalização)
 *   - PedidoService    (registro, pagamento, downloads e relatórios)
 *
 * Amanhã, cada método público abaixo pode virar uma ação de botão JSF
 * (ex.: adicionar, aplicarCupom, finalizarCompra, pagar).
 */
public class CarrinhoPedidoMain {

    private final ProdutoService produtoService;
    private final UsuarioService usuarioService;
    private final PedidoService pedidoService;
    private final CarrinhoService carrinhoService;

    public CarrinhoPedidoMain(ProdutoService produtoService,
                              UsuarioService usuarioService,
                              PedidoService pedidoService,
                              CarrinhoService carrinhoService) {
        this.produtoService = produtoService;
        this.usuarioService = usuarioService;
        this.pedidoService = pedidoService;
        this.carrinhoService = carrinhoService;
    }

    public static void main(String[] args) {
        ProdutoService produtoService = new ProdutoService();
        UsuarioService usuarioService = new UsuarioService();
        PedidoService pedidoService = new PedidoService();
        CarrinhoService carrinhoService = new CarrinhoService(pedidoService);

        Administrador carlos = new Administrador(3, "Carlos", "carlos@loja.com", "Gerente de catálogo");
        new CatalogoMain(produtoService).carregarDadosIniciais();
        new UsuarioMain(usuarioService).carregarDadosIniciais();

        CarrinhoPedidoMain controller = new CarrinhoPedidoMain(
                produtoService, usuarioService, pedidoService, carrinhoService);
        controller.executarFluxo();
        System.out.println("(Catálogo inicializado sob responsabilidade de " + carlos.getNome() + ".)");
    }

    public void executarFluxo() {
        System.out.println("== 3. Controller: CarrinhoPedidoMain (CarrinhoService + PedidoService) ==");

        Cliente ana = (Cliente) usuarioService.buscarPorEmail("ana@email.com").orElseThrow();
        Produto notebook = produtoService.buscarPorId(3).orElseThrow();
        Produto mouse = produtoService.buscarPorId(1).orElseThrow();
        Produto cursoJava = produtoService.buscarPorId(6).orElseThrow();

        // Montagem do carrinho pelo serviço
        Carrinho carrinho = carrinhoService.criarCarrinho(ana);
        carrinhoService.adicionarItem(carrinho, notebook, 1);
        carrinhoService.adicionarItem(carrinho, mouse, 2);
        carrinhoService.adicionarItem(carrinho, cursoJava, 1);
        exibirResumoCarrinho(carrinho);

        // Tentativa além do estoque -> erro de negócio tratado na camada Controller
        try {
            carrinhoService.adicionarItem(carrinho, notebook, 10);
        } catch (RegraDeNegocioException e) {
            System.out.println("Aviso na tela: " + e.getMessage());
        }

        // Desconto com lambda (RegraDeDesconto) e com Cupom
        RegraDeDesconto vinteSeMais500 = subtotal -> subtotal >= 500 ? subtotal * 0.20 : 0.0;
        System.out.println("Total com lambda (20% >= R$ 500): R$ "
                + String.format("%.2f", carrinhoService.calcularTotalComRegra(carrinho, vinteSeMais500)));
        System.out.println("Total com cupom PIXELS10 (10%): R$ "
                + String.format("%.2f", carrinhoService.calcularTotalComCupom(
                        carrinho, new CupomPercentual("PIXELS10", 10.0))));

        // Finalizar compra: gera e registra o Pedido no PedidoService
        Pedido pedido = carrinhoService.finalizarCompra(carrinho);
        System.out.println("Pedido finalizado com status: " + pedido.getStatus()
                + " (" + pedido.getStatus().getDescricao() + ")");
        System.out.println("Carrinho de " + ana.getNome() + " agora tem "
                + carrinho.getItens().size() + " item(ns).");

        // Links digitais devolvidos pelo serviço (sem System.out no model)
        pedidoService.linksDownloadLiberados(pedido)
                .forEach(link -> System.out.println("Download liberado -> " + link));

        // Pagamento: o model devolve o comprovante e o controller exibe
        String comprovante = pedidoService.pagar(pedido, new PagamentoPix(ana.getEmail()));
        System.out.println("Comprovante: " + comprovante);
        System.out.println("Status final: " + pedido.getStatus());

        // Relatório de pedidos por status (EnumMap via PedidoService)
        System.out.println("Pedidos por status:");
        pedidoService.contarPorStatus()
                .forEach((status, qtd) -> System.out.println("  " + status + ": " + qtd));
        System.out.println("Faturamento (pedidos pagos com frete): R$ "
                + String.format("%.2f", pedidoService.calcularFaturamento()));
    }

    private void exibirResumoCarrinho(Carrinho carrinho) {
        System.out.println("----- Carrinho de " + carrinho.getCliente().getNome() + " -----");
        for (ItemCarrinho item : carrinho.getItens()) {
            System.out.println("  " + item.getDescricao()
                    + " [" + item.getProduto().getCategoria().getNome() + "]"
                    + " = R$ " + String.format("%.2f", item.getSubtotal()));
        }
        System.out.println("  Subtotal: R$ " + String.format("%.2f", carrinhoService.calcularSubtotal(carrinho))
                + " | Frete: R$ " + String.format("%.2f", carrinhoService.calcularFrete(carrinho))
                + " | Total c/ frete: R$ "
                + String.format("%.2f", carrinhoService.calcularTotalComFrete(carrinho)));
    }
}
