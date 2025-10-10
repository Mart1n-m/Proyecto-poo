package infraestructura;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * BaseDeDatos
 *  - Carga configuración desde application.properties (o variables de entorno).
 *  - Patrón Singleton para inicializar config una sola vez.
 *  - NO mantiene una conexión global: cada llamada a conexion() devuelve una nueva.
 */
public final class BaseDeDatos {

    private static BaseDeDatos INSTANCIA;

    private String url;
    private String usuario;
    private String clave;

    private BaseDeDatos() {
        cargarConfiguracion();
    }

    public static synchronized BaseDeDatos obtener() {
        if (INSTANCIA == null) {
            INSTANCIA = new BaseDeDatos();
        }
        return INSTANCIA;
    }

    /** Entrega una conexión nueva. Usar try-with-resources para cerrarla. */
    public Connection conexion() throws SQLException {
        return DriverManager.getConnection(url, usuario, clave);
    }

    /* ==================== privados ==================== */

    private void cargarConfiguracion() {
        Properties props = new Properties();
        try (InputStream in = getClass().getClassLoader()
                                        .getResourceAsStream("application.properties")) {
            if (in != null) {
                props.load(in);
            } // si es null, podemos estar usando solo variables de entorno

            // Permite sobreescribir con variables de entorno si existen
            this.url     = primeroNoVacio(System.getenv("DB_URL"),  props.getProperty("db.url"));
            this.usuario = primeroNoVacio(System.getenv("DB_USER"), props.getProperty("db.user"));
            this.clave   = primeroNoVacio(System.getenv("DB_PASS"), props.getProperty("db.pass"));

            if (estaVacio(url) || estaVacio(usuario)) {
                throw new IllegalStateException(
                    "Configuración de BD incompleta. Revisar application.properties o variables de entorno (DB_URL/DB_USER/DB_PASS)."
                );
            }
        } catch (Exception e) {
            throw new RuntimeException("No se pudo cargar la configuración de base de datos", e);
        }
    }

    private static boolean estaVacio(String s) { return s == null || s.isBlank(); }
    private static String primeroNoVacio(String a, String b) { return !estaVacio(a) ? a : b; }
}

