package utez.edu.mx.cotizaviaje;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import utez.edu.mx.cotizaviaje.modules.auth.AuthInterceptor;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SeguridadRolesTest {

    @Autowired
    private MockMvc mockMvc;

    private MockHttpSession sesion(String rol) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(AuthInterceptor.SESSION_USER, 1L);
        session.setAttribute(AuthInterceptor.SESSION_ROL, rol);
        return session;
    }

    @Test
    void sinSesionDevuelve401() throws Exception {
        mockMvc.perform(get("/api/clientes"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void operadorPuedeLeerClientes() throws Exception {
        mockMvc.perform(get("/api/clientes").session(sesion("OPERADOR")))
                .andExpect(status().isOk());
    }

    @Test
    void operadorNoPuedeCrearClientes() throws Exception {
        mockMvc.perform(post("/api/clientes")
                        .session(sesion("OPERADOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Prueba\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void superAdminPuedeVerUsuarios() throws Exception {
        mockMvc.perform(get("/api/usuarios").session(sesion("SUPERADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void administradorNoPuedeVerUsuarios() throws Exception {
        mockMvc.perform(get("/api/usuarios").session(sesion("ADMIN")))
                .andExpect(status().isForbidden());
    }
}
