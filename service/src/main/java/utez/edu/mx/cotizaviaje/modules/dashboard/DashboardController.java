package utez.edu.mx.cotizaviaje.modules.dashboard;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import utez.edu.mx.cotizaviaje.kernel.ApiResponse;
import utez.edu.mx.cotizaviaje.kernel.RequiereRol;
import utez.edu.mx.cotizaviaje.modules.auth.Rol;

@RestController
@RequestMapping("/api/dashboard")
@RequiereRol({Rol.SUPERADMIN, Rol.ADMIN, Rol.OPERADOR})
@AllArgsConstructor
public class DashboardController {
    private final DashboardService dashboardService;

    @GetMapping("")
    public ResponseEntity<ApiResponse> resumen() {
        return dashboardService.resumen();
    }
}
