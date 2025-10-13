package infraestructura;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class JdbcRepositorioIntentosAcceso implements RepositorioIntentosAcceso {
    private final BaseDeDatos base = BaseDeDatos.obtener();

    private static final String SQL = """
        INSERT INTO intentos_acceso
            (login_intentado, usuario_id, exito, motivo, ip, user_agent, creado_en)
        VALUES (?, ?, ?, ?, ?, ?, NOW())
        """;

    @Override
    public void registrar(String loginIntentado,
                          Long usuarioId,
                          boolean exito,
                          String motivo,
                          String ip,
                          String userAgent) {
        // Normalización y defensas:
        String ipSafe = vacioComoNull(trimMax(ip, 45));                 // IPv4/6
        String uaSafe = vacioComoNull(trimMax(userAgent, 255));         // columna VARCHAR(255)

        try (Connection con = base.conexion();
             PreparedStatement ps = con.prepareStatement(SQL)) {

            ps.setString(1, loginIntentado);
            if (usuarioId == null) ps.setNull(2, java.sql.Types.BIGINT); else ps.setLong(2, usuarioId);
            ps.setBoolean(3, exito);
            ps.setString(4, motivo);
            if (ipSafe == null) ps.setNull(5, java.sql.Types.VARCHAR); else ps.setString(5, ipSafe);
            if (uaSafe == null) ps.setNull(6, java.sql.Types.VARCHAR); else ps.setString(6, uaSafe);

            ps.executeUpdate();
        } catch (SQLException e) {
            // No rompas el login si la auditoría falla; solo logueá.
            System.err.println("WARN auditoría: " + e.getMessage());
        }
    }

    /* ===== helpers ===== */
    private static String trimMax(String s, int max) {
        if (s == null) return null;
        s = s.trim();
        return s.length() <= max ? s : s.substring(0, max);
    }
    private static String vacioComoNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }
}
