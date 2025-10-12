package aplicacion;

import infraestructura.BaseDeDatos;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Principal
 *  - Abre conexión a MySQL.
 *  - Hace USE login_poo y muestra las tablas existentes.
 */
public class Principal {

    public static void main(String[] args) {
        System.out.println("Prueba de conexión a MySQL…");

        try (Connection con = BaseDeDatos.obtener().conexion();
             Statement st = con.createStatement()) {

            System.out.println("✅ Conectado correctamente.");

            st.execute("USE login_poo");
            try (ResultSet rs = st.executeQuery("SHOW TABLES")) {
                System.out.println("Tablas en login_poo:");
                while (rs.next()) {
                    System.out.println(" - " + rs.getString(1));
                }
            }

        } catch (Exception e) {
            System.err.println("❌ Error de conexión: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
