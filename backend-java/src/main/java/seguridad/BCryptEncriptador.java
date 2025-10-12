package seguridad;

import org.mindrot.jbcrypt.BCrypt;

public class BCryptEncriptador implements EncriptadorContrasena {
    private final int workFactor;

    public BCryptEncriptador() { this(12); }
    public BCryptEncriptador(int workFactor) { this.workFactor = workFactor; }

    @Override
    public String hash(String contrasenaPlano) {
        return BCrypt.hashpw(contrasenaPlano, BCrypt.gensalt(workFactor));
    }

    @Override
    public boolean verificar(String contrasenaPlano, String hashGuardado) {
        if (hashGuardado == null || hashGuardado.isBlank()) return false;
        return BCrypt.checkpw(contrasenaPlano, hashGuardado);
    }
}
