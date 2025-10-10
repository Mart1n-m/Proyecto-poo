-- Crear base de datos con charset moderno
CREATE DATABASE IF NOT EXISTS login_poo
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

-- Crear usuario de aplicación (modificar nombre y contraseña antes de ejecutar)
CREATE USER IF NOT EXISTS 'USUARIO_AQUI'@'%' IDENTIFIED BY 'CONTRASEÑA_AQUI';

GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX
ON login_poo.* TO 'USUARIO_AQUI'@'%';

FLUSH PRIVILEGES;
