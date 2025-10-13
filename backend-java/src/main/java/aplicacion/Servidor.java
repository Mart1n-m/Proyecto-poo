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

import java.util.HashMap;
import java.util.Map;

import static spark.Spark.*;

public class Servidor {
    private static final Gson gson = new Gson();

    public static void main(String[] args) {
        // Puerto del backend
        port(8080);

        // CORS mínimo para desarrollo (si servís el HTML como file:// o desde otro puerto)
        enableCORS();

        // Opción A: servir estáticos desde carpeta externa ../frontend
        externalStaticFileLocation("../frontend");

        // Inyección manual (simple) de dependencias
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
            Map<?,?> body = gson.fromJson(req.body(), Map.class);
            String login = body.getOrDefault("login", "").toString();
            String password = body.getOrDefault("password", "").toString();

            ResultadoAutenticacion r = auth.iniciarSesion(login, password, req.ip(), req.userAgent());

            Map<String, Object> out = new HashMap<>();
            out.put("exito", r.isExito());
            out.put("motivo", r.getMotivo());
            if (r.getUsuario() != null) {
                Map<String, Object> u = new HashMap<>();
                u.put("id", r.getUsuario().getId());
                u.put("usuario", r.getUsuario().getNombreUsuario());
                u.put("email", r.getUsuario().getEmail());
                u.put("roles", r.getUsuario().getRoles());
                out.put("usuario", u);
            }
            return gson.toJson(out);
        });
    }

    private static void enableCORS() {
        options("/*", (req, res) -> {
            String reqHeaders = req.headers("Access-Control-Request-Headers");
            if (reqHeaders != null) res.header("Access-Control-Allow-Headers", reqHeaders);
            String reqMethod = req.headers("Access-Control-Request-Method");
            if (reqMethod != null) res.header("Access-Control-Allow-Methods", reqMethod);
            return "OK";
        });
        before((Filter) (req, res) -> {
            res.header("Access-Control-Allow-Origin", "*");
            res.header("Access-Control-Allow-Credentials", "true");
            res.header("Access-Control-Allow-Headers", "Content-Type,Authorization");
        });
    }
}
