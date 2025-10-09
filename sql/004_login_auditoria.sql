USE login_poo;

CREATE TABLE IF NOT EXISTS intentos_acceso (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  usuario_id BIGINT NULL,
  login_intentado VARCHAR(120) NOT NULL, -- lo que escribió el usuario (email o nombre)
  ip VARCHAR(45) NULL,                   -- IPv4/IPv6
  exito BOOLEAN NOT NULL,
  motivo VARCHAR(100) NULL,              -- p.ej. 'CLAVE_INCORRECTA' / 'USUARIO_INACTIVO'
  creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_intento_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Indexación típica para reportes y rate-limiting
CREATE INDEX idx_intentos_login_fecha ON intentos_acceso(login_intentado, creado_en);
CREATE INDEX idx_intentos_usuario_fecha ON intentos_acceso(usuario_id, creado_en);
