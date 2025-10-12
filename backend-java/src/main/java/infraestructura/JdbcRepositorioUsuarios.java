package infraestructura;

import dominio.Rol;
import dominio.Usuario;

import java.sql.*;
import java.util.Optional;

public class JdbcRepositorioUsuarios implements RepositorioUsuarios {

    private final BaseDeDatos base = BaseDeDatos.obtener();

    @Override
    public Optional<Usuario> buscarPorLogin(String login) {
        String sql = """
            SELECT u.id, u.nombre_usuario, u.email, u.hash_contrasena, u.esta_activo,
                   u.creado_en, u.actualizado_en,
                   GROUP_CONCAT(r.nombre ORDER BY r.nombre SEPARATOR ',') AS roles
            FROM usuarios u
            LEFT JOIN usuarios_roles ur ON ur.usuario_id = u.id
            LEFT JOIN roles r ON r.id = ur.rol_id
            WHERE u.nombre_usuario = ? OR u.email = ?
            GROUP BY u.id
            """;

        try (Connection con = base.conexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, login);
            ps.setString(2, login);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();

                Usuario u = new Usuario();
                u.setId(rs.getLong("id"));
                u.setNombreUsuario(rs.getString("nombre_usuario"));
                u.setEmail(rs.getString("email"));
                u.setHashContrasena(rs.getString("hash_contrasena"));
                u.setEstaActivo(rs.getBoolean("esta_activo"));

                Timestamp creado = rs.getTimestamp("creado_en");
                Timestamp actualizado = rs.getTimestamp("actualizado_en");
                if (creado != null) u.setCreadoEn(creado.toInstant());
                if (actualizado != null) u.setActualizadoEn(actualizado.toInstant());

                String roles = rs.getString("roles");
                if (roles != null && !roles.isBlank()) {
                    for (String nombreRol : roles.split(",")) {
                        u.getRoles().add(new Rol(null, nombreRol));
                    }
                }
                return Optional.of(u);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar usuario por login", e);
        }
    }

    @Override
    public void actualizarHash(Long usuarioId, String nuevoHash) {
        String sql = "UPDATE usuarios SET hash_contrasena=? WHERE id=?";
        try (Connection con = base.conexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoHash);
            ps.setLong(2, usuarioId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar hash de contraseña", e);
        }
    }

    @Override
    public void asignarRol(Long usuarioId, String nombreRol) {
        String sqlRol = "SELECT id FROM roles WHERE nombre = ?";
        String sqlInsert = "INSERT IGNORE INTO usuarios_roles(usuario_id, rol_id) VALUES(?, ?)";
        try (Connection con = base.conexion();
             PreparedStatement psRol = con.prepareStatement(sqlRol);
             PreparedStatement psIns = con.prepareStatement(sqlInsert)) {

            psRol.setString(1, nombreRol);
            try (ResultSet rs = psRol.executeQuery()) {
                if (!rs.next()) throw new RuntimeException("Rol no encontrado: " + nombreRol);
                long rolId = rs.getLong(1);
                psIns.setLong(1, usuarioId);
                psIns.setLong(2, rolId);
                psIns.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al asignar rol", e);
        }
    }
}
