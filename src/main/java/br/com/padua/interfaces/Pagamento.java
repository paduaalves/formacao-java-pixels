package br.com.padua.interfaces;

/*
 * Contrato para formas de pagamento.
 * Cada implementação (em service) define cálculo e validação da cobrança.
 */
public interface Pagamento {

    String getNome();

    Double calcularValorFinal(Double valor);

    // Tenta cobrar e devolve o texto do comprovante.
    // Lança PagamentoRecusadoException se a cobrança for recusada.
    String processar(Double valorFinal);
}
