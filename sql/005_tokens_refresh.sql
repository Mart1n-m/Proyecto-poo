USE login_poo;

CREATE TABLE IF NOT EXISTS tokens_refresh (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  usuario_id BIGINT NOT NULL,
  token_hash VARCHAR(255) NOT NULL UNIQUE,
  emitido_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  expira_en TIMESTAMP NOT NULL,
  esta_revocado BOOLEAN NOT NULL DEFAULT FALSE,
  user_agent VARCHAR(200) NULL,
  ip VARCHAR(45) NULL,
  CONSTRAINT fk_tr_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE INDEX idx_tr_usuario_expira ON tokens_refresh(usuario_id, expira_en);
