package utez.edu.mx.cotizaviaje.modules.auth;

import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@AllArgsConstructor
public class AuthController {
    private final AuthService authService;

    public record LoginRequest(String username, String password) {
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest payload, HttpSession session) {
        Optional<Usuario> encontrado = authService.login(payload.username(), payload.password());

        if (encontrado.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Usuario o contraseña incorrectos", "error", true));
        }

        Usuario usuario = encontrado.get();
        session.setAttribute(AuthInterceptor.SESSION_USER, usuario.getId());
        session.setAttribute(AuthInterceptor.SESSION_ROL, usuario.getRol().name());
        session.setAttribute("username", usuario.getUsername());
        session.setAttribute("nombre", usuario.getNombre());

        return ResponseEntity.ok(Map.of(
                "message", "Sesión iniciada",
                "error", false,
                "data", Map.of(
                        "username", usuario.getUsername(),
                        "nombre", usuario.getNombre(),
                        "rol", usuario.getRol().name()
                )
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("message", "Sesión cerrada", "error", false));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(HttpSession session) {
        Object nombre = session.getAttribute("nombre");
        Object username = session.getAttribute("username");
        Object rol = session.getAttribute(AuthInterceptor.SESSION_ROL);

        if (nombre == null || username == null || rol == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "No autorizado", "error", true));
        }

        return ResponseEntity.ok(Map.of(
                "message", "Operación exitosa",
                "error", false,
                "data", Map.of(
                        "username", username.toString(),
                        "nombre", nombre.toString(),
                        "rol", rol.toString()
                )
        ));
    }
}
