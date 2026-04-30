package _DAM.Cine_V2.servicio;

import _DAM.Cine_V2.security.JwtUtil;
import _DAM.Cine_V2.dto.login.LoginRequestDTO;
import _DAM.Cine_V2.dto.login.LoginResponseDTO;
import _DAM.Cine_V2.dto.login.RegisterRequestDTO;
import _DAM.Cine_V2.dto.usuario.UsuarioInputDTO;
import _DAM.Cine_V2.dto.usuario.UsuarioOutputDTO;
import _DAM.Cine_V2.mapper.UsuarioMapper;
import _DAM.Cine_V2.modelo.Rol;
import _DAM.Cine_V2.modelo.Usuario;
import _DAM.Cine_V2.repositorio.RolRepository;
import _DAM.Cine_V2.repositorio.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

// @Service indica a Spring que esta clase contiene la lógica de negocio y debe inyectarla donde se necesite.
@Service
// @RequiredArgsConstructor (de Lombok) genera un constructor automáticamente para todas las variables marcadas como 'final', realizando la Inyección de Dependencias.
@RequiredArgsConstructor
public class UsuarioService {

    // Dependencias necesarias para que el servicio funcione.
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder; // Sirve para hashear/cifrar contraseñas
    private final JwtUtil jwtUtil; // Sirve para generar y validar los tokens de sesión


    // Obtiene todos los usuarios de la base de datos y los convierte a DTOs para no exponer datos sensibles (como la contraseña).
    public List<UsuarioOutputDTO> findAll() {
        return usuarioRepository.findAll().stream()
                .map(usuarioMapper::toDTO)
                .collect(Collectors.toList());
    }

    // Busca un usuario por su ID. Si no lo encuentra, lanza una excepción que detiene el proceso.
    public UsuarioOutputDTO findById(Long id) {
        return usuarioRepository.findById(id)
                .map(usuarioMapper::toDTO)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + id));
    }

    // @Transactional asegura que, si hay un error a mitad de guardar (ej. falla la asignación de roles), no se guarde nada a medias en la BD.
    @Transactional
    public UsuarioOutputDTO save(UsuarioInputDTO usuarioDTO) {
        // 1. Convertimos los datos de entrada (DTO) a un objeto que entiende la base de datos (Entidad).
        Usuario usuario = usuarioMapper.toEntity(usuarioDTO);

        // 2. Gestión de Roles: Si el DTO trae roles, los buscamos en la BD y se los asignamos al usuario.
        if (usuarioDTO.roles() != null && !usuarioDTO.roles().isEmpty()) {
            Set<Rol> roles = new HashSet<>();
            for (String rolNombre : usuarioDTO.roles()) {
                Rol rol = rolRepository.findByNombre(rolNombre)
                        .orElseThrow(() -> new RuntimeException("Rol no encontrado: " + rolNombre));
                roles.add(rol);
            }
            usuario.setRoles(roles);
        }

        // 3. Gestión de Contraseña (¡CORREGIDO!): Ahora sí se cifra la contraseña antes de guardarla.
        if (usuarioDTO.password() != null && !usuarioDTO.password().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(usuarioDTO.password()));
        }

        // 4. Guardamos en BD y devolvemos la versión limpia (DTO) al controlador.
        Usuario saved = usuarioRepository.save(usuario);
        return usuarioMapper.toDTO(saved);
    }

    // Actualiza un usuario existente. Funciona de manera similar al save, pero buscando primero al usuario.
    @Transactional
    public UsuarioOutputDTO update(Long id, UsuarioInputDTO usuarioDTO) {
        // 1. Verificamos que el usuario realmente existe.
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + id));

        // 2. Sobrescribimos los datos antiguos con los nuevos que vienen en el DTO.
        usuarioMapper.update(usuarioDTO, usuario);

        // 3. Gestión de Roles (igual que en save).
        if (usuarioDTO.roles() != null) {
            Set<Rol> roles = new HashSet<>();
            for (String rolNombre : usuarioDTO.roles()) {
                Rol rol = rolRepository.findByNombre(rolNombre)
                        .orElseThrow(() -> new RuntimeException("Rol no encontrado: " + rolNombre));
                roles.add(rol);
            }
            usuario.setRoles(roles);
        }

        // 4. Gestión de Contraseña (¡CORREGIDO!): Ciframos la nueva contraseña si el usuario decide cambiarla.
        if (usuarioDTO.password() != null && !usuarioDTO.password().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(usuarioDTO.password()));
        }

        return usuarioMapper.toDTO(usuarioRepository.save(usuario));
    }

    // Elimina un usuario. Primero comprueba si existe para evitar errores en la base de datos.
    public void deleteById(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new RuntimeException("Usuario no encontrado con ID: " + id);
        }
        usuarioRepository.deleteById(id);
    }

    // Método de autenticación para que los usuarios inicien sesión.
    public LoginResponseDTO login(LoginRequestDTO req) {
        // 1. Buscamos al usuario por su email.
        Usuario u = usuarioRepository.findByEmail(req.email())
                .orElseThrow(() -> new BadCredentialsException("Usuario no encontrado"));

        // 2. Comparamos la contraseña en texto plano (req.password()) con la versión cifrada en BD (u.getPassword()).
        if (!passwordEncoder.matches(req.password(), u.getPassword()))
            throw new BadCredentialsException("Contraseña incorrecta");

        // 3. Si todo es correcto, generamos el pase VIP (Token JWT) para que pueda hacer peticiones a la API.
        String token = jwtUtil.generateToken(u);

        // 4. Devolvemos la respuesta exitosa con el token.
        return new LoginResponseDTO(
                u.getEmail(),
                "Login exitoso",
                token
        );
    }

    // Método para que nuevos usuarios se den de alta en el sistema.
    public void register(RegisterRequestDTO req) {
        Usuario u = new Usuario();
        u.setEmail(req.email());

        // 1. Ciframos la contraseña obligatoriamente antes de guardar.
        u.setPassword(passwordEncoder.encode(req.password()));

        // 2. Asignación de rol por defecto (¡CORREGIDO!): Se asigna "USER", no "ADMIN", por seguridad.
        // Fallo poder cambiar de usuario a admin
        Rol rolUser = rolRepository.findByNombre("USER")
                .orElseThrow(() -> new RuntimeException("Rol no encontrado"));

        Set<Rol> roles = new HashSet<>();
        roles.add(rolUser);
        u.setRoles(roles);

        // 3. Guardamos el nuevo usuario en la base de datos.
        usuarioRepository.save(u);
    }
}