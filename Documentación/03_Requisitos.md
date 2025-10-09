## ⚙️ *Requisitos Funcionales*

1. El sistema debe permitir el *registro de nuevos usuarios* con validación de datos básicos.
2. Debe ofrecer *inicio de sesión seguro*, validando credenciales mediante cifrado de contraseñas.
3. El sistema debe gestionar *roles de usuario* (por ejemplo, administrador o usuario estándar).
4. Debe implementar un *control de sesión activo*, permitiendo iniciar y cerrar sesión correctamente.
5. Se registrarán los *intentos de acceso* (exitosos y fallidos) en la base de datos.
6. El sistema debe permitir *fácil integración con otros módulos* o proyectos futuros.
7. La interfaz debe ser *clara, responsiva y accesible*.

---

## 🧩 *Requisitos No Funcionales*

1. *Escalabilidad:* el diseño debe permitir la extensión a nuevos módulos sin alterar el núcleo del login.
2. *Seguridad:* las contraseñas deben almacenarse cifradas; las conexiones con la base de datos deben ser seguras.
3. *Mantenibilidad:* el código debe seguir los principios SOLID y estar documentado con claridad.
4. *Usabilidad:* la interfaz debe ser intuitiva y de rápida respuesta.
5. *Portabilidad:* el sistema debe poder ejecutarse tanto en entornos locales como remotos, y adaptarse a distintos sistemas operativos.
6. *Eficiencia:* las consultas y validaciones deben ser optimizadas para evitar sobrecarga del sistema.
7. *Fiabilidad:* el login debe responder de manera consistente ante errores o intentos fallidos de autenticación.
8. *Compatibilidad:* debe poder integrarse con frameworks o librerías modernas (por ejemplo, Spring Boot o Flask) en caso de ampliación futura.
