package autenticacion;

import dominio.Usuario;
import infraestructura.RepositorioIntentosAcceso;
import infraestructura.RepositorioUsuarios;
import seguridad.EncriptadorContrasena;

import java.util.Objects;
import java.util.Optional;

public class ServicioAutenticacion {

    private final RepositorioUsuarios repoUsuarios;
    private final RepositorioIntentosAcceso repoIntentos;
    private final EncriptadorContrasena encriptador;

    public ServicioAutenticacion(RepositorioUsuarios repoUsuarios,
                                 RepositorioIntentosAcceso repoIntentos,
                                 EncriptadorContrasena encriptador) {
        this.repoUsuarios = Objects.requireNonNull(repoUsuarios);
        this.repoIntentos = Objects.requireNonNull(repoIntentos);
        this.encriptador  = Objects.requireNonNull(encriptador);
    }

    /**
     * Flujo:
     * - busca usuario por login (usuario o email)
     * - si no existe: audita fallo
     * - si existe y tiene hash "TO_BE_HASHED": primer seteo → genera hash con la contraseña ingresada,
     *   lo actualiza, asigna rol ADMIN al admin (si querés) y audita "primer_seteo"
     * - si existe y está inactivo: fallo
     * - si la contraseña coincide con bcrypt: éxito
     * - si no: fallo
     */
    public ResultadoAutenticacion iniciarSesion(String login, String contrasenaPlano, String ip, String userAgent) {
        Optional<Usuario> opt = repoUsuarios.buscarPorLogin(login);
        if (opt.isEmpty()) {
            repoIntentos.registrar(login, null, false, "usuario_no_encontrado", ip, userAgent);
            return ResultadoAutenticacion.fallo("usuario_no_encontrado");
        }

        Usuario u = opt.get();

        // Primer seteo: convertimos TO_BE_HASHED en un hash real, con la contraseña ingresada
        if ("TO_BE_HASHED".equals(u.getHashContrasena())) {
            String nuevoHash = encriptador.hash(contrasenaPlano);
            repoUsuarios.actualizarHash(u.getId(), nuevoHash);
            // (opcional) aseguramos rol ADMIN al admin inicial
            repoUsuarios.asignarRol(u.getId(), "ADMIN");
            repoIntentos.registrar(login, u.getId(), true, "primer_seteo", ip, userAgent);

            // refrescar usuario con el nuevo hash (opcional)
            u.setHashContrasena(nuevoHash);
            return ResultadoAutenticacion.primerSeteo(u);
        }

        if (!u.isEstaActivo()) {
            repoIntentos.registrar(login, u.getId(), false, "usuario_inactivo", ip, userAgent);
            return ResultadoAutenticacion.fallo("usuario_inactivo");
        }

        boolean ok = encriptador.verificar(contrasenaPlano, u.getHashContrasena());
        if (!ok) {
            repoIntentos.registrar(login, u.getId(), false, "credenciales_invalidas", ip, userAgent);
            return ResultadoAutenticacion.fallo("credenciales_invalidas");
        }

        repoIntentos.registrar(login, u.getId(), true, "ok", ip, userAgent);
        return ResultadoAutenticacion.ok(u);
    }
}
