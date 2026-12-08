package utez.edu.mx.cotizaviaje.modules.auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(usuarioRepository, passwordEncoder);
    }

    @Test
    void loginValidoDevuelveUsuario() {
        Usuario usuario = new Usuario();
        usuario.setUsername("admin");
        usuario.setPasswordHash("hash");
        usuario.setRol(Rol.ADMIN);

        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("clave", "hash")).thenReturn(true);

        assertThat(authService.login("admin", "clave")).contains(usuario);
    }

    @Test
    void loginConClaveIncorrectaDevuelveVacio() {
        Usuario usuario = new Usuario();
        usuario.setPasswordHash("hash");

        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("mala", "hash")).thenReturn(false);

        assertThat(authService.login("admin", "mala")).isEmpty();
    }

    @Test
    void loginConDatosNulosDevuelveVacio() {
        assertThat(authService.login(null, "clave")).isEmpty();
        assertThat(authService.login("admin", null)).isEmpty();
    }
}
