package br.com.padua;

import java.util.List;

/*
 * EXERCÍCIO 2 (slide 24): painel de usuários com instanceof.
 */
public class PainelUsuarios {

    public static void imprimirResumoInstanceof(List<Usuario> usuarios) {
        Integer clientes = 0;
        Integer administradores = 0;
        for (Usuario u : usuarios) {
            if (u instanceof Cliente) {
                clientes++;
            } else if (u instanceof Administrador) {
                administradores++;
            }
        }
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
