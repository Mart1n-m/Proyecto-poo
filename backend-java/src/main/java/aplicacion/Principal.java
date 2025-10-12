package aplicacion;

import autenticacion.ResultadoAutenticacion;
import autenticacion.ServicioAutenticacion;
import infraestructura.JdbcRepositorioIntentosAcceso;
import infraestructura.JdbcRepositorioUsuarios;
import infraestructura.RepositorioIntentosAcceso;
import infraestructura.RepositorioUsuarios;
import seguridad.BCryptEncriptador;
import seguridad.EncriptadorContrasena;

public class Principal {
    public static void main(String[] args) {
        System.out.println("Demo de autenticación…");

        RepositorioUsuarios repoUsuarios = new JdbcRepositorioUsuarios();
        RepositorioIntentosAcceso repoIntentos = new JdbcRepositorioIntentosAcceso();
        EncriptadorContrasena encriptador = new BCryptEncriptador(12);

        ServicioAutenticacion auth = new ServicioAutenticacion(repoUsuarios, repoIntentos, encriptador);

        String ip = "127.0.0.1";
        String ua = "CLI-Demo";

        // 1) Intento con usuario inexistente
        System.out.println("1) Inexistente: " + auth.iniciarSesion("noexiste", "123", ip, ua));

        // 2) Primer seteo del admin: con TO_BE_HASHED, toma la contraseña que ingreses y la graba como hash
        System.out.println("2) Primer seteo: " + auth.iniciarSesion("admin", "admin123", ip, ua));

        // 3) Reintentar con la contraseña recién seteada (debe ser ok)
        System.out.println("3) Login correcto: " + auth.iniciarSesion("admin", "admin123", ip, ua));

        // 4) Intento con contraseña inválida
        System.out.println("4) Password inválida: " + auth.iniciarSesion("admin", "mala", ip, ua));

        System.out.println("Listo.");
    }
}
