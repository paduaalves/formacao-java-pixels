package br.com.padua;

/*
 * GENERICS (aula de hoje): Caixa<T>
 *
 * Uma caixa que guarda UMA coisa. Mas que coisa? Um produto? Um texto?
 * Um cliente? Em vez de escrever CaixaDeProduto, CaixaDeTexto,
 * CaixaDeCliente..., escrevemos UMA classe com um "espaço em branco"
 * para o tipo: o T (de Type).
 *
 *   Caixa<String>   -> T vira String   (só aceita e devolve texto)
 *   Caixa<Produto>  -> T vira Produto  (só aceita e devolve produto)
 *
 * Quem decide o T é quem USA a classe, na hora do new. O compilador
 * confere o tipo antes do programa rodar e dispensa o cast.
 */
public class Caixa<T> {

    private T conteudo;

    public void guardar(T conteudo) {
        this.conteudo = conteudo;
    }

    // Devolve T: quem recebe já sabe o tipo, sem (cast).
    public T pegar() {
        return conteudo;
    }

    public Boolean estaVazia() {
        return conteudo == null;
    }
}
