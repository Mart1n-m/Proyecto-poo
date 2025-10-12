package aplicacion;

import dominio.Usuario;
import infraestructura.JdbcRepositorioUsuarios;
import infraestructura.RepositorioUsuarios;

public class Principal {
    public static void main(String[] args) {
        System.out.println("Pruebas RepositorioUsuarios…");

        RepositorioUsuarios repo = new JdbcRepositorioUsuarios();

        // 1) Buscar por login (nombre de usuario o email)
        repo.buscarPorLogin("admin").ifPresentOrElse(
            u -> System.out.println("Encontrado por usuario: " + u),
            () -> System.out.println("No existe admin")
        );

        repo.buscarPorLogin("admin@demo.com").ifPresentOrElse(
            u -> System.out.println("Encontrado por email: " + u),
            () -> System.out.println("No existe por email")
        );

        // 2) (Opcional) Asignar rol ADMIN al admin si no lo tiene
        repo.buscarPorLogin("admin").ifPresent(u -> {
            boolean yaEsAdmin = u.getRoles().stream().anyMatch(r -> "ADMIN".equals(r.getNombre()));
            if (!yaEsAdmin) {
                repo.asignarRol(u.getId(), "ADMIN");
                System.out.println("Rol ADMIN asignado al admin.");
            }
        });

        System.out.println("Listo.");
    }
}
