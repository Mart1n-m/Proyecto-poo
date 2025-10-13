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
    port(5050);
    staticFiles.location("/public"); // sirve /index.html desde resources/public
    get("/", (req, res) -> {
      res.redirect("/index.html");
      return null;
    });

    // CORS básico (por las dudas)
    options("/*", (req, res) -> {
      res.header("Access-Control-Allow-Origin", "*");
      return "OK";
    });
    before((Filter) (req, res) -> res.header("Access-Control-Allow-Origin", "*"));

    // Salud
    get("/api/salud", (q, r) -> {
      r.type("application/json");
      return "{\"ok\":true}";
    });

    // ===== Dependencias de dominio =====
    RepositorioUsuarios repoU = new JdbcRepositorioUsuarios();
    RepositorioIntentosAcceso repoI = new JdbcRepositorioIntentosAcceso();
    EncriptadorContrasena enc = new BCryptEncriptador(12);
    ServicioAutenticacion auth = new ServicioAutenticacion(repoU, repoI, enc);

    // ===== LOGIN =====
    post("/api/login", (req, res) -> {
      res.type("application/json");
      Map<String, Object> body = gson.fromJson(req.body(), Map.class);
      String login = Objects.toString(body.get("login"), "");
      String password = Objects.toString(body.get("password"), "");

      ResultadoAutenticacion rta = auth.iniciarSesion(login, password, req.ip(), req.userAgent());

      Map<String, Object> out = new HashMap<>();
      out.put("exito", rta.isExito());
      out.put("motivo", rta.getMotivo());
      if (rta.getUsuario() != null) {
        Map<String, Object> u = new HashMap<>();
        u.put("id", rta.getUsuario().getId());
        u.put("usuario", rta.getUsuario().getNombreUsuario());
        u.put("email", rta.getUsuario().getEmail());
        u.put("roles", rta.getUsuario().getRoles());
        out.put("usuario", u);
      }
      return gson.toJson(out);
    });

    awaitInitialization();
    System.out.println("Servidor en http://127.0.0.1:5050  (index en /index.html)");
  }
}
