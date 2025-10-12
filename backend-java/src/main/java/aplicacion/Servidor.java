package aplicacion;

import autenticacion.ResultadoAutenticacion;
import autenticacion.ServicioAutenticacion;
import com.google.gson.Gson;
import infraestructura.JdbcRepositorioIntentosAcceso;
import infraestructura.JdbcRepositorioUsuarios;
import infraestructura.RepositorioIntentosAcceso;
import infraestructura.RepositorioUsuarios;
import seguridad.BCryptEncriptador;
import seguridad.EncriptadorContrasena;
import spark.Filter;
import spark.Request;
import spark.Response;

import java.util.HashMap;
import java.util.Map;

import static spark.Spark.*;

public class Servidor {

    private static final Gson gson = new Gson();

    public static void main(String[] args) {
        // Puerto
        port(8080);

        // CORS básico para dev (si abrís el HTML como file:// o desde otro puerto)
        enableCORS();

        // Rutas estáticas (opción A: servir carpeta frontend externa)
        // Poné la ruta absoluta o relativa al run:
        externalStaticFileLocation("../frontend");

        // Dependencias de dominio
        RepositorioUsuarios repoUsuarios = new JdbcRepositorioUsuarios();
        RepositorioIntentosAcceso repoIntentos = new JdbcRepositorioIntentosAcceso();
        EncriptadorContrasena encriptador = new BCryptEncriptador(12);
        ServicioAutenticacion auth = new ServicioAutenticacion(repoUsuarios, repoIntentos, encriptador);

        // Healthcheck
        get("/api/salud", (req, res) -> {
            res.type("application/json");
            return "{\"ok\":true}";
        });

        // Login
        post("/api/login", (req, res) -> {
            res.type("application/json");
            Map<String, String> body = gson.fromJson(req.body(), Map.class);
            String login = body.getOrDefault("login", "");
            String password = body.getOrDefault("password", "");

            String ip = req.ip();
            String ua = req.userAgent();

            ResultadoAutenticacion r = auth.iniciarSesion(login, password, ip, ua);

            Map<String, Object> out = new HashMap<>();
            out.put("exito", r.isExito());
            out.put("motivo", r.getMotivo());

            if (r.getUsuario() != null) {
                Map<String, Object> u = new HashMap<>();
                u.put("id", r.getUsuario().getId());
                u.put("usuario", r.getUsuario().getNombreUsuario());
                u.put("email", r.getUsuario().getEmail());
                u.put("roles", r.getUsuario().getRoles()); // nombres
                out.put("usuario", u);
            }
            // Nota: acá podrías generar un token temporal de sesión (in-memory) o JWT en el Paso 6
            return gson.toJson(out);
        });
    }

    // CORS simple para desarrollo
    private static void enableCORS() {
        options("/*", (request, response) -> {
            String reqHeaders = request.headers("Access-Control-Request-Headers");
            if (reqHeaders != null) response.header("Access-Control-Allow-Headers", reqHeaders);

            String reqMethod = request.headers("Access-Control-Request-Method");
            if (reqMethod != null) response.header("Access-Control-Allow-Methods", reqMethod);
            return "OK";
        });
        before((Filter) (Request request, Response response) -> {
            response.header("Access-Control-Allow-Origin", "*");
            response.header("Access-Control-Allow-Credentials", "true");
            response.header("Access-Control-Allow-Headers", "Content-Type,Authorization");
        });
    }
}
