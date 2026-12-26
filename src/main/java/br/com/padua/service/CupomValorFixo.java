package br.com.padua.service;

import br.com.padua.interfaces.Cupom;

public class CupomValorFixo implements Cupom {

    private String codigo;
    private Double valor;

    public CupomValorFixo(String codigo, Double valor) {
        this.codigo = codigo;
        this.valor = valor;
    }

    @Override
    public String getCodigo() {
        return codigo;
    }

    // O desconto nunca passa do subtotal (total não fica negativo).
    @Override
    public Double calcularDesconto(Double subtotal) {
        return Math.min(valor, subtotal);
    }
}
