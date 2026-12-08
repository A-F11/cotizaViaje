package utez.edu.mx.cotizaviaje;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;
import utez.edu.mx.cotizaviaje.modules.auth.Rol;
import utez.edu.mx.cotizaviaje.modules.auth.UsuarioRepository;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class CotizaviajeApplicationTests {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void contextLoads() {
        assertThat(context).isNotNull();
    }

    @Test
    void seededUsersCoverAllRoles() {
        assertThat(usuarioRepository.findAll())
                .extracting(usuario -> usuario.getRol())
                .contains(Rol.SUPERADMIN, Rol.ADMIN, Rol.OPERADOR);
    }
}
