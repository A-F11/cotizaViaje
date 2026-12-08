package utez.edu.mx.cotizaviaje.modules.auth;

import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class AuthService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public Optional<Usuario> login(String username, String password) {
        if (username == null || password == null) {
            return Optional.empty();
        }

        return usuarioRepository.findByUsername(username.trim())
                .filter(usuario -> passwordEncoder.matches(password, usuario.getPasswordHash()));
    }
}
