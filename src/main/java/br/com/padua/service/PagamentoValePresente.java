package br.com.padua.service;

import br.com.padua.exception.PagamentoRecusadoException;
import br.com.padua.interfaces.Pagamento;

/*
 * EXERCÍCIO 1 (slide 24): mais uma forma de pagamento.
 * O Pedido NÃO muda: ele só conhece o contrato Pagamento.
 */
public class PagamentoValePresente implements Pagamento {

    private Double saldo;

    public PagamentoValePresente(Double saldo) {
        this.saldo = saldo;
    }

    public Double getSaldo() {
        return saldo;
    }

    @Override
    public String getNome() {
        return "Vale-presente";
    }

    @Override
    public Double calcularValorFinal(Double valor) {
        return valor;   // sem desconto nem taxa
    }

    @Override
    public String processar(Double valorFinal) {
        if (saldo < valorFinal) {
            throw new PagamentoRecusadoException("Vale-presente recusado: saldo R$ "
                    + String.format("%.2f", saldo) + " insuficiente (faltam R$ "
                    + String.format("%.2f", valorFinal - saldo) + ").");
        }
        saldo -= valorFinal;
        return "Vale-presente aprovado. Saldo restante: R$ " + String.format("%.2f", saldo);
    }
}
