package seguridad;

public interface EncriptadorContrasena {
    String hash(String contrasenaPlano);
    boolean verificar(String contrasenaPlano, String hashGuardado);
}
