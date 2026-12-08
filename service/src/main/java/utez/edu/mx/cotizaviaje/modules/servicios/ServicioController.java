package utez.edu.mx.cotizaviaje.modules.servicios;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import utez.edu.mx.cotizaviaje.kernel.ApiResponse;
import utez.edu.mx.cotizaviaje.kernel.RequiereRol;
import utez.edu.mx.cotizaviaje.modules.auth.Rol;

@RestController
@RequestMapping("/api/servicios")
@RequiereRol({Rol.SUPERADMIN, Rol.ADMIN, Rol.OPERADOR})
@AllArgsConstructor
public class ServicioController {
    private final ServicioService servicioService;

    @GetMapping("")
    public ResponseEntity<ApiResponse> findAll() {
        return servicioService.findAll();
    }

    @PostMapping("")
    @RequiereRol({Rol.SUPERADMIN, Rol.ADMIN})
    public ResponseEntity<ApiResponse> save(@RequestBody ServicioRequest payload) {
        return servicioService.save(payload);
    }

    @PutMapping("/{id}")
    @RequiereRol({Rol.SUPERADMIN, Rol.ADMIN})
    public ResponseEntity<ApiResponse> update(@PathVariable Long id, @RequestBody ServicioRequest payload) {
        return servicioService.update(id, payload);
    }

    @DeleteMapping("/{id}")
    @RequiereRol({Rol.SUPERADMIN, Rol.ADMIN})
    public ResponseEntity<ApiResponse> desactivar(@PathVariable Long id) {
        return servicioService.desactivar(id);
    }
}
