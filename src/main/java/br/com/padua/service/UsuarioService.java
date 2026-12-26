package br.com.padua.service;

import br.com.padua.exception.DadoInvalidoException;
import br.com.padua.model.Administrador;
import br.com.padua.model.Cliente;
import br.com.padua.model.Usuario;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

/*
 * CAMADA DE SERVIÇO: cadastro, autenticação e consultas de usuários.
 *
 * Absorve a responsabilidade que antes estava em PainelUsuarios, agora sem
 * imprimir nada no console: devolve dados para o controller decidir como exibir.
 */
public class UsuarioService {

    private final List<Usuario> usuarios = new ArrayList<>();

    public void cadastrar(Usuario usuario) {
        if (usuario == null) {
            throw new DadoInvalidoException("Usuário não pode ser nulo.");
        }
        if (buscarPorEmail(usuario.getEmail()).isPresent()) {
            throw new DadoInvalidoException("E-mail já cadastrado: " + usuario.getEmail());
        }
        usuarios.add(usuario);
    }

    public void definirSenha(Usuario usuario, String senha) {
        usuario.definirSenha(senha);
    }

    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarios.stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    public Optional<Usuario> autenticar(String email, String senha) {
        return usuarios.stream()
                .filter(u -> u.autenticar(email, senha))
                .findFirst();
    }

    public List<Usuario> listarTodos() {
        return new ArrayList<>(usuarios);
    }

    public long contarClientes() {
        return usuarios.stream()
                .filter(u -> u instanceof Cliente)
                .count();
    }

    public long contarAdministradores() {
        return usuarios.stream()
                .filter(u -> u instanceof Administrador)
                .count();
    }

    public List<String> listarCargosAdministradores() {
        List<String> cargos = new ArrayList<>();
        for (Usuario u : usuarios) {
            if (u instanceof Administrador admin) {
                cargos.add(admin.getNome() + " -> " + admin.getCargo());
            }
        }
        return cargos;
    }

    // Reaproveita o encadeamento Predicate + Function visto em Lambdas e Streams.
    public List<String> listarContatosPorDominio(String dominio) {
        Predicate<Cliente> emailValido = c -> c.getEmail().endsWith(dominio);
        Function<Cliente, String> contato = c -> c.getNome() + " <" + c.getEmail() + ">";
        return usuarios.stream()
                .filter(u -> u instanceof Cliente)
                .map(u -> (Cliente) u)
                .filter(emailValido)
                .map(contato)
                .toList();
    }
}
