package infraestructura;

import dominio.Usuario;
import java.util.Optional;

public interface RepositorioUsuarios {
    /** Busca por nombre de usuario o email (login flexible). */
    Optional<Usuario> buscarPorLogin(String login);

    /** Actualiza el hash de contraseña del usuario. */
    void actualizarHash(Long usuarioId, String nuevoHash);

    /** Asigna un rol por nombre al usuario (si ya existe en la tabla roles). */
    void asignarRol(Long usuarioId, String nombreRol);
}
