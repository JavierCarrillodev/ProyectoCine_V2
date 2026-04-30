# Cine V2 - Sistema de Gestión de Cine

Bienvenido al proyecto **Cine V2**, una solución robusta desarrollada con **Spring Boot** para la gestión integral de un cine. Este sistema permite administrar desde películas y actores hasta la venta de entradas, todo bajo un entorno seguro mediante autenticación **JWT**.

---

## Tecnologías Utilizadas

El proyecto se basa en un stack moderno y eficiente:

*   **Backend:** Java 21 & Spring Boot 3.4.x (v4.0.2 en pom.xml)
*   **Base de Datos:** PostgreSQL
*   **Seguridad:** Spring Security & JSON Web Tokens (JWT)
*   **Persistencia:** Spring Data JPA
*   **Mapeo de Objetos:** MapStruct & Lombok
*   **Contenedores:** Docker & Docker Compose
*   **Documentación API:** Postman

---

## Arquitectura del Proyecto

El proyecto sigue una arquitectura por capas limpia y escalable:

*   **`modelo`**: Entidades JPA que representan las tablas de la base de datos.
*   **`repositorio`**: Interfaces que extienden `JpaRepository` para el acceso a datos.
*   **`servicio`**: Capa de lógica de negocio.
*   **`controlador`**: Endpoints REST que gestionan las peticiones HTTP.
*   **`dto`**: Objetos de transferencia de datos para separar la API del modelo interno.
*   **`mapper`**: Interfaces MapStruct para la conversión automática entre Entidades y DTOs.
*   **`security`**: Configuración completa de seguridad JWT.

---

## Seguridad JWT

La seguridad está implementada de forma stateless utilizando tokens JWT. 

### Flujo de Autenticación:
1.  **Registro/Login:** El usuario se registra o inicia sesión en `/api/v1/auth`.
2.  **Generación de Token:** Tras un login exitoso, el servidor devuelve un token JWT.
3.  **Autorización:** El cliente debe incluir el token en la cabecera `Authorization: Bearer <token>` para acceder a rutas protegidas.
4.  **Roles:** Soporta múltiples roles por usuario (ej. `ROLE_ADMIN`, `ROLE_USER`) mediante una relación `@ManyToMany`.

---

## Credenciales de Prueba

Gracias al `DataLoader`, el sistema viene con usuarios preconfigurados para pruebas:

*   **Administrador:**
    *   **Email:** `admin@cine.com`
    *   **Password:** `admin`
*   **Usuario Estándar:**
    *   **Email:** `user@cine.com`
    *   **Password:** `user`

> **Nota:** En producción, las contraseñas deben estar encriptadas (BCrypt).

---

## Entidades del Dominio

| Entidad | Descripción |
| :--- | :--- |
| **Usuario / Rol** | Gestión de usuarios y permisos. |
| **Pelicula** | Información detallada de los films (Título, Género, etc.). |
| **Actor / Director** | Base de datos de artistas vinculados a películas. |
| **Sala** | Configuración de las salas del cine (Capacidad, Nombre). |
| **Funcion** | Horarios y sesiones de las películas en salas específicas. |
| **Entrada / Venta** | Registro de ventas y gestión de tickets individuales. |

---

## Configuración y Ejecución

### Requisitos Previos
*   Java 21
*   Maven
*   Docker & Docker Compose

### Pasos para empezar
1.  **Levantar la base de datos:**
    ```bash
    docker-compose up -d
    ```
    Esto levantará un contenedor con **PostgreSQL** (puerto 5434) y **pgAdmin** (puerto 8088).

2.  **Configurar variables de entorno (opcional):**
    Asegúrate de que el secreto JWT en `application.properties` es seguro.

3.  **Ejecutar la aplicación:**
    ```bash
    ./mvnw spring-boot:run
    ```

4.  **Acceder a la API:**
    La base URL es `http://localhost:8081/api/v1`.

---

## Pruebas con Postman

He incluido una colección de Postman: `Cine V2 API.postman_collection.json` en la raíz del proyecto con todos los endpoints configurados para facilitar las pruebas de la API.

---

## Documentación Adicional

Encuentra aquí recursos detallados sobre el funcionamiento y aprendizaje del proyecto:

*   **Seguridad:**
    *   [Documento Explicativo JWT](Documento-explicativo.md): Detalles técnicos sobre la implementación y resolución de errores.
*   **Diseño:**
    *   [Diagrama ER](diagrama_er.puml): Esquema de base de datos en formato PlantUML.