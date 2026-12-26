package br.com.padua.model;

public class CupomPercentual implements Cupom {

    private String codigo;
    private Double percentual;

    public CupomPercentual(String codigo, Double percentual) {
        this.codigo = codigo;
        this.percentual = percentual;
    }

    @Override
    public String getCodigo() {
        return codigo;
    }

    @Override
    public Double calcularDesconto(Double subtotal) {
        return subtotal * percentual / 100.0;
    }
}
