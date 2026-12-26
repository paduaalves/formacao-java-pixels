package br.com.padua.interfaces;

/*
 * Interface funcional para regras de desconto passadas via lambda.
 */
@FunctionalInterface
public interface RegraDeDesconto {

    Double calcularDesconto(Double subtotal);
}
