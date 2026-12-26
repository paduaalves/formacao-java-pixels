package br.com.padua.model;

/*
 * ADMINISTRADOR (novo na aula 08)
 *
 * Também É UM Usuario: herda id, nome, email, senha, setEmail,
 * definirSenha e autenticar sem copiar uma linha sequer.
 *
 * O que é só dele: o cargo e as ações de quem cuida da loja
 * (reajustar preço, repor estoque). Cliente não tem esses métodos.
 *
 * Repare: aqui dentro escrevemos getNome(), e não nome.
 * O atributo nome é private em Usuario. Ele EXISTE no objeto, mas só
 * a própria classe Usuario mexe nele direto.
 */
public class Administrador extends Usuario {

    private String cargo;

    public Administrador(Integer id, String nome, String email, String cargo) {
        super(id, nome, email);
        this.cargo = cargo;
    }

    public String getCargo() {
        return cargo;
    }

    // A validação do preço continua morando no Produto (setPreco).
    public void reajustarPreco(Produto produto, Double novoPreco) {
        produto.setPreco(novoPreco);
    }

    public void reporEstoque(Produto produto, Integer quantidade) {
        produto.reporEstoque(quantidade);
    }

    @Override
    public String formatarDados() {
        return super.formatarDados() + "\n  Administrador | cargo: " + cargo;
    }

    // Implementa o método abstrato de Usuario (aula 09).
    @Override
    public String getPerfil() {
        return "ADMINISTRADOR";
    }
}
