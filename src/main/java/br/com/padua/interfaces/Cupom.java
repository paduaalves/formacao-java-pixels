package br.com.padua.interfaces;

/*
 * Contrato para regras de cupom de desconto.
 */
public interface Cupom {

    String getCodigo();

    Double calcularDesconto(Double subtotal);
}
