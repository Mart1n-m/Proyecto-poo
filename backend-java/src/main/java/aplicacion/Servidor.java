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
import java.util.Objects;

import static spark.Spark.*;

public class Servidor {

    private static final Gson gson = new Gson();

    public static void main(String[] args) {
        System.out.println("Servidor HTTP en http://localhost:5050");

        // Puerto
        port(5050);

        // CORS mínimo para desarrollo
        enableCORS();

        // Opción A: servir estáticos desde carpeta externa ../public
        staticFiles.location("/public"); // ahora Spark sirve los archivos desde resources/public
        get("/", (req, res) -> { res.redirect("/index.html"); return null; }); // redirige raíz a index.html


        // Dependencias del dominio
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

            Map<String, Object> body = gson.fromJson(req.body(), Map.class);
            String login    = Objects.toString(body.get("login"), "");
            String password = Objects.toString(body.get("password"), "");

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

