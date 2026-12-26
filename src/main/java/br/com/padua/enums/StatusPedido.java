package br.com.padua.enums;

/*
 * ENUM: lista fixa de status possíveis do pedido.
 * Fluxo: ABERTO -> FECHADO -> PAGO
 * As regras de transição de status moram em PedidoService.
 */
public enum StatusPedido {

    ABERTO("Em montagem, aceita itens e desconto"),
    FECHADO("Fechado, aguardando pagamento"),
    PAGO("Pagamento aprovado");

    private final String descricao;

    StatusPedido(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
