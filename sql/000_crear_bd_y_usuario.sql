-- Crear base de datos con charset moderno
CREATE DATABASE IF NOT EXISTS login_poo
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

-- Crear usuario de aplicación con privilegios mínimos sobre esta BD
-- Cambiá 'app_user' y 'AppPass!2025' por los que quieras
CREATE USER IF NOT EXISTS 'app_user'@'%' IDENTIFIED BY 'AppPass!2025';

GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX
ON login_poo.* TO 'app_user'@'%';

FLUSH PRIVILEGES;
