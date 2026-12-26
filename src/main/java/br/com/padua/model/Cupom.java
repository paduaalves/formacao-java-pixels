package br.com.padua.model;

/*
 * DESAFIO (slide 25): Cupom é um contrato. Cada tipo de cupom
 * calcula o desconto do seu jeito.
 */
public interface Cupom {

    String getCodigo();

    // Quanto de desconto (em reais) este cupom dá sobre o subtotal.
    Double calcularDesconto(Double subtotal);
}
