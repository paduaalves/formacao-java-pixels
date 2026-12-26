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
 * CAMADA DE SERVIÇO: cadastro, validação de e-mail/senha, login e consultas de usuários.
 *
 * Concentra as regras que antes estavam em Usuario, Cliente, Administrador e PainelUsuarios.
 */
public class UsuarioService {

    private final List<Usuario> usuarios = new ArrayList<>();

    public void cadastrar(Usuario usuario) {
        if (usuario == null) {
            throw new DadoInvalidoException("Usuário não pode ser nulo.");
        }
        validarEmail(usuario.getEmail());
        if (buscarPorEmail(usuario.getEmail()).isPresent()) {
            throw new DadoInvalidoException("E-mail já cadastrado: " + usuario.getEmail());
        }
        usuarios.add(usuario);
    }

    public void validarEmail(String email) {
        if (email == null || !email.contains("@") || email.contains(" ")) {
            throw new DadoInvalidoException("E-mail inválido: " + email);
        }
    }

    public void atualizarEmail(Usuario usuario, String novoEmail) {
        validarEmail(novoEmail);
        usuario.setEmail(novoEmail);
    }

    public void definirSenha(Usuario usuario, String senha) {
        if (senha == null || senha.length() < 6) {
            throw new DadoInvalidoException("Senha recusada para " + usuario.getNome() + ": mínimo de 6 caracteres.");
        }
        usuario.setSenha(senha);
    }

    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarios.stream()
                .filter(u -> u.getEmail() != null && u.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    public Optional<Usuario> autenticar(String email, String senha) {
        return usuarios.stream()
                .filter(u -> u.getSenha() != null
                        && u.getEmail().equals(email)
                        && u.getSenha().equals(senha))
                .findFirst();
    }

    public String obterPerfil(Usuario usuario) {
        if (usuario instanceof Cliente) {
            return "CLIENTE";
        }
        if (usuario instanceof Administrador) {
            return "ADMINISTRADOR";
        }
        return "USUARIO";
    }

    public String formatarDados(Usuario usuario) {
        String base = "Usuário #" + usuario.getId() + ": " + usuario.getNome() + " <" + usuario.getEmail() + ">";
        if (usuario instanceof Cliente c) {
            return base + "\n  Cliente | CPF " + c.getCpf() + " | tel. " + c.getTelefone() + " | " + c.getEndereco();
        }
        if (usuario instanceof Administrador a) {
            return base + "\n  Administrador | cargo: " + a.getCargo();
        }
        return base;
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
