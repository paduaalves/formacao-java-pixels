package br.com.padua;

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
    public Boolean processar(Double valorFinal) {
        if (saldo < valorFinal) {
            System.out.println("Vale-presente recusado: saldo R$ " + String.format("%.2f", saldo)
                    + " insuficiente (faltam R$ " + String.format("%.2f", valorFinal - saldo) + ").");
            return false;
        }
        saldo -= valorFinal;
        System.out.println("Vale-presente aprovado. Saldo restante: R$ " + String.format("%.2f", saldo));
        return true;
    }
}
