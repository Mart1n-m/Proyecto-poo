package autenticacion;

import dominio.Usuario;

public class ResultadoAutenticacion {
    private final boolean exito;
    private final String motivo;   // "ok", "credenciales_invalidas", "usuario_inactivo", "usuario_no_encontrado", "primer_seteo"
    private final Usuario usuario; // null si fallo

    private ResultadoAutenticacion(boolean exito, String motivo, Usuario usuario) {
        this.exito = exito; this.motivo = motivo; this.usuario = usuario;
    }

    public static ResultadoAutenticacion ok(Usuario u) { return new ResultadoAutenticacion(true, "ok", u); }
    public static ResultadoAutenticacion primerSeteo(Usuario u) { return new ResultadoAutenticacion(true, "primer_seteo", u); }
    public static ResultadoAutenticacion fallo(String motivo) { return new ResultadoAutenticacion(false, motivo, null); }

    public boolean isExito() { return exito; }
    public String getMotivo() { return motivo; }
    public Usuario getUsuario() { return usuario; }

    @Override public String toString() {
        return "ResultadoAutenticacion{exito=%s, motivo='%s', usuario=%s}".formatted(exito, motivo, usuario);
    }
}
