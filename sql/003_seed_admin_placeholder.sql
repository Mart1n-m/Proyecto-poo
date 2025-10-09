USE login_poo;

-- Creamos admin con un marcador en el hash para luego reemplazarlo desde código
INSERT INTO usuarios (nombre_usuario, email, hash_contrasena, esta_activo)
VALUES ('admin', 'admin@demo.com', 'TO_BE_HASHED', TRUE)
ON DUPLICATE KEY UPDATE nombre_usuario = nombre_usuario;

-- (El rol ADMIN se asignará desde código cuando generes el hash real)
