package br.com.padua.model;

/*
 * INTERFACE FUNCIONAL: tem UM único método abstrato.
 *
 * Como só existe um método, não precisamos criar uma classe inteira
 * (como CupomPercentual) para cada regra: basta escrever uma LAMBDA.
 *
 *   RegraDeDesconto dezPorCento = subtotal -> subtotal * 0.10;
 *
 * @FunctionalInterface é opcional, mas faz o compilador RECUSAR a
 * interface se alguém, no futuro, adicionar um segundo método abstrato.
 */
@FunctionalInterface
public interface RegraDeDesconto {

    // Recebe o subtotal e devolve QUANTO de desconto (em reais) a regra dá.
    Double calcularDesconto(Double subtotal);
}
