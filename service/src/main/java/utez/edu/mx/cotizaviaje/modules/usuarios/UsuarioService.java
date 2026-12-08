package utez.edu.mx.cotizaviaje.modules.usuarios;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import utez.edu.mx.cotizaviaje.kernel.ApiResponse;
import utez.edu.mx.cotizaviaje.modules.auth.Rol;
import utez.edu.mx.cotizaviaje.modules.auth.Usuario;
import utez.edu.mx.cotizaviaje.modules.auth.UsuarioRepository;

import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    private ResponseEntity<ApiResponse> responder(String message, Object data, HttpStatus status) {
        return new ResponseEntity<>(new ApiResponse(message, data, status.isError(), status), status);
    }

    private UsuarioResponse mapear(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getUsername(), usuario.getNombre(), usuario.getRol());
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse> findAll() {
        List<UsuarioResponse> usuarios = usuarioRepository.findAll().stream().map(this::mapear).toList();
        return responder("Operación exitosa", usuarios, HttpStatus.OK);
    }

    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<ApiResponse> save(UsuarioRequest payload) {
        if (payload.username() == null || payload.username().isBlank()
                || payload.password() == null || payload.password().isBlank()
                || payload.nombre() == null || payload.nombre().isBlank()
                || payload.rol() == null) {
            return responder("Usuario, contraseña, nombre y rol son obligatorios", null, HttpStatus.BAD_REQUEST);
        }

        String username = payload.username().trim();
        if (usuarioRepository.findByUsername(username).isPresent()) {
            return responder("El usuario ya existe", null, HttpStatus.CONFLICT);
        }

        Usuario usuario = new Usuario();
        usuario.setUsername(username);
        usuario.setPasswordHash(passwordEncoder.encode(payload.password()));
        usuario.setNombre(payload.nombre().trim());
        usuario.setRol(payload.rol());

        return responder("Usuario registrado", mapear(usuarioRepository.save(usuario)), HttpStatus.CREATED);
    }

    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<ApiResponse> update(Long id, UsuarioRequest payload) {
        Optional<Usuario> encontrado = usuarioRepository.findById(id);
        if (encontrado.isEmpty()) {
            return responder("Usuario no encontrado", null, HttpStatus.NOT_FOUND);
        }

        if (payload.username() == null || payload.username().isBlank()
                || payload.nombre() == null || payload.nombre().isBlank()
                || payload.rol() == null) {
            return responder("Usuario, nombre y rol son obligatorios", null, HttpStatus.BAD_REQUEST);
        }

        String username = payload.username().trim();
        Optional<Usuario> duplicado = usuarioRepository.findByUsername(username);
        if (duplicado.isPresent() && !duplicado.get().getId().equals(id)) {
            return responder("El usuario ya existe", null, HttpStatus.CONFLICT);
        }

        Usuario usuario = encontrado.get();
        Rol rolAnterior = usuario.getRol();
        usuario.setUsername(username);
        usuario.setNombre(payload.nombre().trim());
        usuario.setRol(payload.rol());

        if (payload.password() != null && !payload.password().isBlank()) {
            usuario.setPasswordHash(passwordEncoder.encode(payload.password()));
        }

        if (rolAnterior == Rol.SUPERADMIN && usuario.getRol() != Rol.SUPERADMIN && esUnicoSuperAdmin(id)) {
            return responder("Debe existir al menos un SuperAdmin", null, HttpStatus.CONFLICT);
        }

        return responder("Usuario actualizado", mapear(usuarioRepository.save(usuario)), HttpStatus.OK);
    }

    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<ApiResponse> delete(Long id) {
        Optional<Usuario> encontrado = usuarioRepository.findById(id);
        if (encontrado.isEmpty()) {
            return responder("Usuario no encontrado", null, HttpStatus.NOT_FOUND);
        }

        if (encontrado.get().getRol() == Rol.SUPERADMIN && esUnicoSuperAdmin(id)) {
            return responder("No se puede eliminar el único SuperAdmin", null, HttpStatus.CONFLICT);
        }

        usuarioRepository.deleteById(id);
        return responder("Usuario eliminado", null, HttpStatus.OK);
    }

    private boolean esUnicoSuperAdmin(Long idExcluido) {
        return usuarioRepository.findAll().stream()
                .filter(usuario -> usuario.getRol() == Rol.SUPERADMIN)
                .filter(usuario -> !usuario.getId().equals(idExcluido))
                .count() == 0;
    }
}
