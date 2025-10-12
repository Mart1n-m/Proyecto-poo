package infraestructura;

public interface RepositorioIntentosAcceso {
    void registrar(String loginIntentado,
                   Long usuarioId,       // puede ser null si no existe
                   boolean exito,
                   String motivo,        // ej: "credenciales_invalidas", "usuario_inactivo", "primer_seteo", "ok"
                   String ip,
                   String userAgent);
}
