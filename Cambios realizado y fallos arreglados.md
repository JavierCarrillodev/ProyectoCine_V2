#       JWT

Documentación de la implementación de seguridad JWT en el proyecto Cine V2, basada en la práctica guiada del profesor con las adaptaciones y correcciones necesarias para nuestro proyecto.

---



## Cambios que he realizado

### 1. CineUserDetailsService — Adaptación del modelo de roles

**Código de la Practica-Guiada** — Usaba un campo `String rol` (un solo rol por usuario) he cambiado lo siguiente:

```java
return User.builder()
        .username(u.getEmail())
        .password(u.getPassword())
        .roles(u.getRol())       // Asigna los permisos
        .build();
```

 Nuestro modelo `Usuario` tiene una relación `@ManyToMany` con la entidad `Rol` (varios roles por usuario), por lo que es necesario cambiar cómo se asignan las authorities:

```java
return User.builder()
        .username(u.getEmail())
        .password(u.getPassword())
        .authorities(
                u.getRoles().stream()
                        .map(r -> new SimpleGrantedAuthority("ROLE_" + r.getNombre()))
                        .toList()
        )
        .build();
```

El método `.roles()` espera un `String`, pero nuestro modelo tiene objetos `Rol`. Necesitamos convertirlos a `SimpleGrantedAuthority` con el prefijo `ROLE_` que Spring Security exige para que `hasRole('ADMIN')` funcione correctamente.

---

### 3. SecurityConfig — Rutas y sesiones

**Cambio 1: Nombre del método**
```
public SecurityFilterChain filterChain(HttpSecurity http)
public SecurityFilterChain securityFilterChain(HttpSecurity http)
```

**Cambio 2: Patrón de rutas públicas**
```diff
.requestMatchers("/auth/**").permitAll()
.requestMatchers("/api/*/auth/**").permitAll()
```
> Nuestro `AuthController` tiene `@RequestMapping("/api/v1/auth")`, así que la ruta completa es `/api/v1/auth/register`. Tenemos que adaptarlo con nuestras rutas.

---

### Creación de usuarios ADMIN y USER

En el método `register` del `UsuarioService`, el rol se asigna con esta línea:

```java
Rol rolUser = rolRepository.findByNombre("USER")
        .orElseThrow(() -> new RuntimeException("Rol no encontrado"));
```

Para crear un usuario con rol **ADMIN**, simplemente se cambia `"USER"` por `"ADMIN"`:

```java
Rol rolUser = rolRepository.findByNombre("ADMIN")
        .orElseThrow(() -> new RuntimeException("Rol no encontrado"));
```

De esta forma, al hacer `POST /api/v1/auth/register`, el usuario registrado tendrá el rol correspondiente y al hacer login recibirá un token JWT con ese rol en los claims.

---

## Errores encontrados y soluciones

### Error 1: `NoSuchBeanDefinitionException` para ActorMapper

```
Parameter 1 of constructor in ActorService required a bean of type 
'ActorMapper' that could not be found.
```

**Causa:** MapStruct no había generado la implementación `ActorMapperImpl` con la anotación `@Component`.

**Solución:** Ejecutar `mvn clean compile` para que el annotation processor de MapStruct generara el código automáticamente.

---

### Error 3: `403 Forbidden` al registrar usuario

**Causa:** La variable `base_url` en Postman estaba configurada como `http://localhost:8081` en vez de `http://localhost:8081/api/v1`, por lo que las peticiones iban a rutas incorrectas que no coincidían con el patrón `permitAll()`.

**Solución:** Configurar `base_url = http://localhost:8081/api/v1` en las variables de Postman.


Y con esto dariamos por finalizada la tarea Práctica guiada - Admin funcionando con Token.





