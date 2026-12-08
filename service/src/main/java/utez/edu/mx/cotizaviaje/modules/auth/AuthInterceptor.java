package utez.edu.mx.cotizaviaje.modules.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import utez.edu.mx.cotizaviaje.kernel.RequiereRol;

import java.util.Arrays;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    public static final String SESSION_USER = "usuarioId";
    public static final String SESSION_ROL = "rol";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute(SESSION_USER) == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"message\":\"No autorizado\",\"data\":null,\"error\":true,\"status\":\"UNAUTHORIZED\"}");
            return false;
        }

        if (handler instanceof HandlerMethod metodo) {
            RequiereRol anotacion = metodo.getMethodAnnotation(RequiereRol.class);
            if (anotacion == null) {
                anotacion = metodo.getBeanType().getAnnotation(RequiereRol.class);
            }

            if (anotacion != null && !tieneRol(session, anotacion)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"message\":\"Sin permisos para esta operación\",\"data\":null,\"error\":true,\"status\":\"FORBIDDEN\"}");
                return false;
            }
        }

        return true;
    }

    private boolean tieneRol(HttpSession session, RequiereRol anotacion) {
        Object valor = session.getAttribute(SESSION_ROL);
        if (valor == null) {
            return false;
        }

        try {
            Rol rol = Rol.valueOf(valor.toString());
            return Arrays.asList(anotacion.value()).contains(rol);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
