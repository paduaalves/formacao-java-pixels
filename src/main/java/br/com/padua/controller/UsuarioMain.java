package br.com.padua.controller;

import br.com.padua.exception.RegraDeNegocioException;
import br.com.padua.model.Administrador;
import br.com.padua.model.Cliente;
import br.com.padua.model.Usuario;
import br.com.padua.service.UsuarioService;
import java.util.Optional;

/*
 * SIMULAÇÃO DE CONTROLLER (futuro UsuarioBean / LoginBean do JSF).
 *
 * Responsabilidades:
 *   - Cadastrar e autenticar usuários através do UsuarioService
 *   - Exibir o painel de resumo e mensagens de validação (hoje no console)
 */
public class UsuarioMain {

    private final UsuarioService usuarioService;

    public UsuarioMain(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    public static void main(String[] args) {
        UsuarioService usuarioService = new UsuarioService();
        UsuarioMain controller = new UsuarioMain(usuarioService);
        controller.carregarDadosIniciais();
        controller.executarFluxo();
    }

    public void carregarDadosIniciais() {
        Cliente ana = new Cliente(1, "Ana", "ana@email.com", "85999999999", "Rua A, 10", "12345678900");
        Cliente bruno = new Cliente(2, "Bruno", "bruno@loja.org", "85988888888", "Rua B, 20", "98765432100");
        Administrador carlos = new Administrador(3, "Carlos", "carlos@loja.com", "Gerente de catálogo");

        usuarioService.cadastrar(ana);
        usuarioService.cadastrar(bruno);
        usuarioService.cadastrar(carlos);
        usuarioService.definirSenha(ana, "segredo123");
    }

    public void executarFluxo() {
        System.out.println("== 2. Controller: UsuarioMain (UsuarioService) ==");

        System.out.println("Clientes: " + usuarioService.contarClientes()
                + " | Administradores: " + usuarioService.contarAdministradores());

        System.out.println("Cargos de administradores:");
        usuarioService.listarCargosAdministradores()
                .forEach(linha -> System.out.println("  " + linha));

        System.out.println("Clientes com @email.com:");
        usuarioService.listarContatosPorDominio("@email.com")
                .forEach(linha -> System.out.println("  " + linha));

        // Teste de cadastro com senha curta -> exceção vira mensagem amigável
        Cliente carla = new Cliente(4, "Carla", "carla@email.com", "85977777777", "Rua C, 30", "11122233344");
        try {
            usuarioService.cadastrar(carla);
            usuarioService.definirSenha(carla, "123");
        } catch (RegraDeNegocioException e) {
            System.out.println("Aviso na tela: " + e.getMessage());
        }

        // Login válido e inválido
        exibirResultadoLogin("ana@email.com", "segredo123");
        exibirResultadoLogin("ana@email.com", "errada");

        // Exibição polimórfica: o model devolve String, o controller imprime
        System.out.println("Dados de um usuário cadastrado:");
        usuarioService.buscarPorEmail("ana@email.com")
                .ifPresent(u -> System.out.println(usuarioService.formatarDados(u)));
    }

    private void exibirResultadoLogin(String email, String senha) {
        Optional<Usuario> autenticado = usuarioService.autenticar(email, senha);
        if (autenticado.isPresent()) {
            Usuario u = autenticado.get();
            System.out.println("Login OK: " + u.getNome() + " [" + usuarioService.obterPerfil(u) + "]");
        } else {
            System.out.println("Login recusado para " + email + ".");
        }
    }
}
