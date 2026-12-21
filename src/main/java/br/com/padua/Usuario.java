package br.com.padua;

import br.com.padua.exception.DadoInvalidoException;

/*
 * AULA 08 - HERANÇA: a classe MÃE (superclasse)
 *
 * Na aula 07 ficou a pergunta: a loja vai ter clientes E administradores.
 * Os dois têm id, nome, e-mail e senha. Copiar e colar esses atributos
 * nas duas classes? Não: o que é comum sobe para uma classe mãe.
 *
 *            Usuario            (o que TODO usuário tem e faz)
 *           /       \
 *      Cliente    Administrador (só o que é DIFERENTE de cada um)
 *
 * Teste do "é-um": um Cliente É UM Usuario; um Administrador É UM Usuario.
 * Se a frase soa estranha, não é herança (Pedido é um Carrinho? Não!).
 *
 * AULA 09: Usuario virou ABSTRATA (abstract class). Na loja, todo
 * usuário é um cliente ou um administrador: new Usuario(...) não faz
 * sentido e agora nem compila. Mas "Usuario u = new Cliente(...)" pode
 * (polimorfismo).
 *
 * Os atributos continuam private (aula 06). As filhas HERDAM os métodos
 * public (getNome, setEmail, autenticar...), mas não enxergam os
 * atributos private da mãe: dentro de Administrador, usamos getNome().
 */
public abstract class Usuario implements Identificavel {

    private Integer id;
    private String nome;
    private String email;
    private String senha;

    // A senha não entra no construtor: ela é definida depois, com regra.
    public Usuario(Integer id, String nome, String email) {
        this.id = id;
        this.nome = nome;
        this.email = email;
    }

    @Override
    public Integer getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    // Não existe getSenha de propósito: senha não sai do objeto.

    // Veio do Cliente da aula 07, agora recusando espaço também.
    // Corrigido AQUI, vale para TODOS os usuários (Cliente e Administrador).
    public void setEmail(String email) {
        if (email == null || !email.contains("@") || email.contains(" ")) {
            throw new DadoInvalidoException("E-mail inválido: " + email);
        }
        this.email = email;
    }

    public void definirSenha(String senha) {
        if (senha == null || senha.length() < 6) {
            throw new DadoInvalidoException("Senha recusada para " + nome + ": mínimo de 6 caracteres.");
        }
        this.senha = senha;
        System.out.println("Senha de " + nome + " definida.");
    }

    // Login: confere e-mail e senha. equals compara o CONTEÚDO dos textos.
    public Boolean autenticar(String email, String senha) {
        return this.senha != null && this.email.equals(email) && this.senha.equals(senha);
    }

    /*
     * MÉTODO ABSTRATO (aula 09): sem corpo, só a assinatura.
     * Usuario não sabe qual é o perfil, mas OBRIGA toda filha a dizer.
     * Cliente devolve "CLIENTE", Administrador devolve "ADMINISTRADOR".
     * (No Spring, esse texto vira o perfil de acesso: aulas 20+.)
     */
    public abstract String getPerfil();

    // As filhas vão SOBRESCREVER este método para mostrar os próprios dados.
    public void exibirDados() {
        System.out.println("Usuário #" + id + ": " + nome + " <" + email + ">");
    }
}
