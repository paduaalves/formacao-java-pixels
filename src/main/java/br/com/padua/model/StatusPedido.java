package br.com.padua.model;

/*
 * ENUM: uma lista FIXA de valores possíveis.
 *
 * Antes, o status do pedido era uma String ("ABERTO", "PAGO"...) e dois
 * Boolean (fechado, pago). Com String, um erro de digitação ("PAGDO")
 * compila e só dá problema na hora de rodar. Com enum, o compilador
 * só aceita os valores que listamos aqui.
 *
 * Um enum também é uma classe: pode ter atributos, construtor e métodos.
 * Cada valor abaixo é um objeto criado uma única vez pelo Java.
 *
 * Fluxo do pedido: ABERTO -> FECHADO -> PAGO
 */
public enum StatusPedido {

    ABERTO("Em montagem, aceita itens e desconto"),
    FECHADO("Fechado, aguardando pagamento"),
    PAGO("Pagamento aprovado");

    private final String descricao;

    // O construtor de enum é sempre privado: só o próprio enum cria seus valores.
    StatusPedido(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    // Regra que mora junto do enum: só pedido ABERTO pode ser alterado.
    public boolean permiteAlteracao() {
        return this == ABERTO;
    }
}
