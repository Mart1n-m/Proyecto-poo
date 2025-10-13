-- Migración: agregar user_agent a la auditoría de intentos de acceso
USE login_poo;

ALTER TABLE intentos_acceso
  ADD COLUMN user_agent VARCHAR(255) NULL AFTER ip;

-- (opcional) índice útil para consultas por fecha
CREATE INDEX IF NOT EXISTS idx_intentos_creado_en ON intentos_acceso (creado_en);
