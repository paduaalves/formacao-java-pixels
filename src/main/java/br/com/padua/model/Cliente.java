package br.com.padua.model;

/*
 * ENTIDADE DE MODELO (pronta para virar @Entity no Hibernate).
 * Apenas atributos, construtores, getters e setters.
 */
public class Cliente extends Usuario {

    private String telefone;
    private String endereco;
    private String cpf;

    public Cliente() {
    }

    public Cliente(Integer id, String nome, String email, String telefone, String endereco, String cpf) {
        super(id, nome, email);
        this.telefone = telefone;
        this.endereco = endereco;
        this.cpf = cpf;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }
}
