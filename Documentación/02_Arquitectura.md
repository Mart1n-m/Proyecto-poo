
## 🧱 *Arquitectura del Sistema*

El diseño se estructura bajo una *arquitectura en capas*, promoviendo el bajo acoplamiento y la alta cohesión entre componentes.
El sistema se dividirá en:

1. *Capa de presentación (Front-End)*

   * Tecnologías: *HTML5, CSS3 y JavaScript*.
   * Responsabilidad: interfaz de usuario moderna y responsiva, validación básica de formularios y comunicación con el back-end mediante peticiones HTTP (fetch/AJAX).

2. *Capa de lógica de negocio (Back-End)*

   * Lenguaje principal: *Java* (utilizando POO y principios SOLID).
   * Alternativamente, se prevé una versión en *Python* para validar portabilidad y comparativa entre lenguajes.
   * Aquí se implementarán los *patrones de diseño*:

     * Factory Method para instanciación flexible de servicios de autenticación.
     * Strategy para distintas políticas de validación o cifrado.
     * Singleton para la configuración global o conexión a la base de datos.

3. *Capa de persistencia (Base de Datos)*

   * Motor: *MySQL*.
   * Rol: almacenamiento seguro de usuarios, roles y logs de acceso.
   * Conexión gestionada mediante una clase DatabaseConnection (Singleton), asegurando una única instancia de conexión a lo largo del ciclo de vida del sistema.

La arquitectura prioriza la *escalabilidad*, permitiendo agregar módulos futuros (como paneles de usuario, recuperación de contraseña, roles, permisos o auditorías) sin romper el diseño existente.
