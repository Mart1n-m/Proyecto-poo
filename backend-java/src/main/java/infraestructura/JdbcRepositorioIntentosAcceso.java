package infraestructura;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class JdbcRepositorioIntentosAcceso implements RepositorioIntentosAcceso {
    private final BaseDeDatos base = BaseDeDatos.obtener();

    private static final String SQL = """
        INSERT INTO intentos_acceso(login_intentado, usuario_id, exito, motivo, ip, user_agent, creado_en)
        VALUES (?, ?, ?, ?, ?, ?, NOW())
        """;

    @Override
    public void registrar(String loginIntentado, Long usuarioId, boolean exito, String motivo, String ip, String userAgent) {
        try (Connection con = base.conexion();
             PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setString(1, loginIntentado);
            if (usuarioId == null) ps.setNull(2, java.sql.Types.BIGINT); else ps.setLong(2, usuarioId);
            ps.setBoolean(3, exito);
            ps.setString(4, motivo);
            ps.setString(5, ip);
            ps.setString(6, userAgent);
            ps.executeUpdate();
        } catch (SQLException e) {
            // no romper el login si la auditoría falla; loguear si quisieras
            System.err.println("WARN: no se pudo registrar el intento de acceso: " + e.getMessage());
        }
    }
}
