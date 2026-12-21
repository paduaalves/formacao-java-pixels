package br.com.padua;

import java.util.List;

/*
 * EXERCÍCIO 2 (slide 24): painel de usuários com instanceof.
 */
public class PainelUsuarios {

    // STREAM: filter + count no lugar de dois contadores e um for.
    public static void imprimirResumoInstanceof(List<Usuario> usuarios) {
        long clientes = usuarios.stream().filter(u -> u instanceof Cliente).count();
        long administradores = usuarios.stream().filter(u -> u instanceof Administrador).count();
        System.out.println("Clientes: " + clientes + " | Administradores: " + administradores);
    }

    public static void listarCargos(List<Usuario> usuarios) {
        for (Usuario u : usuarios) {
            if (u instanceof Administrador admin) {
                System.out.println(admin.getNome() + " -> " + admin.getCargo());
            }
        }
    }
}
