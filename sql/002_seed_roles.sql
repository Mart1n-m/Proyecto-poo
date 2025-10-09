USE login_poo;

INSERT IGNORE INTO roles(nombre, descripcion)
VALUES ('ADMIN', 'Administrador del sistema'),
       ('USUARIO', 'Usuario estándar');
