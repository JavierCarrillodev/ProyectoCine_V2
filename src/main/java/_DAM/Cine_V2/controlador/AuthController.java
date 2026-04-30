package _DAM.Cine_V2.controlador;

import _DAM.Cine_V2.dto.login.LoginRequestDTO;
import _DAM.Cine_V2.dto.login.LoginResponseDTO;
import _DAM.Cine_V2.dto.login.RegisterRequestDTO;
import _DAM.Cine_V2.dto.login.RegisterResponseDTO;
import _DAM.Cine_V2.servicio.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Define la clase como un controlador API REST (las respuestas serán automáticamente en formato JSON)
@RestController
// Ruta base para todos los endpoints de esta clase (ej: http://tudominio.com/api/v1/auth/...)
@RequestMapping("/api/v1/auth")
// Inyecta automáticamente el UsuarioService a través del constructor
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioService service;

    // Endpoint para registrar nuevos usuarios (POST a /api/v1/auth/register)
    @PostMapping("/register")
    public ResponseEntity<RegisterResponseDTO> register(
            @RequestBody RegisterRequestDTO req // Mapea el JSON del cuerpo de la petición al DTO
    ) {
        // Delega la lógica de registro al servicio
        service.register(req);
        // Devuelve un código HTTP 201 (Created) indicando que el recurso se guardó con éxito
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new RegisterResponseDTO(req.email(), "Creado"));
    }

    // Endpoint para iniciar sesión (POST a /api/v1/auth/login)
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(
            @RequestBody LoginRequestDTO req // Recibe email y contraseña
    ) {
        // Llama al servicio (que verificará credenciales y generará el token) y devuelve un HTTP 200 (OK)
        return ResponseEntity.ok(service.login(req));
    }
}