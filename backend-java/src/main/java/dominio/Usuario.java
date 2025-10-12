package dominio;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class Usuario {
    private Long id;
    private String nombreUsuario;
    private String email;
    private String hashContrasena;
    private boolean estaActivo;
    private Instant creadoEn;
    private Instant actualizadoEn;

    private final List<Rol> roles = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getHashContrasena() { return hashContrasena; }
    public void setHashContrasena(String hashContrasena) { this.hashContrasena = hashContrasena; }

    public boolean isEstaActivo() { return estaActivo; }
    public void setEstaActivo(boolean estaActivo) { this.estaActivo = estaActivo; }

    public Instant getCreadoEn() { return creadoEn; }
    public void setCreadoEn(Instant creadoEn) { this.creadoEn = creadoEn; }

    public Instant getActualizadoEn() { return actualizadoEn; }
    public void setActualizadoEn(Instant actualizadoEn) { this.actualizadoEn = actualizadoEn; }

    public List<Rol> getRoles() { return roles; }

    @Override public String toString() {
        return "Usuario{id=%d, usuario='%s', email='%s', activo=%s, roles=%s}"
                .formatted(id, nombreUsuario, email, estaActivo, roles);
    }
}
