package utez.edu.mx.cotizaviaje.modules.cotizaciones;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import utez.edu.mx.cotizaviaje.kernel.ApiResponse;
import utez.edu.mx.cotizaviaje.kernel.RequiereRol;
import utez.edu.mx.cotizaviaje.modules.auth.Rol;
import utez.edu.mx.cotizaviaje.modules.cotizaciones.dto.CotizacionRequest;

@RestController
@RequestMapping("/api/cotizaciones")
@RequiereRol({Rol.SUPERADMIN, Rol.ADMIN, Rol.OPERADOR})
@AllArgsConstructor
public class CotizacionController {
    private final CotizacionService cotizacionService;

    @GetMapping("")
    public ResponseEntity<ApiResponse> findAll(
            @RequestParam(name = "estado", required = false) String estado,
            @RequestParam(name = "q", required = false) String q) {
        return cotizacionService.findAll(estado, q);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> findById(@PathVariable Long id) {
        return cotizacionService.findById(id);
    }

    @PostMapping("")
    public ResponseEntity<ApiResponse> save(@RequestBody CotizacionRequest payload) {
        return cotizacionService.save(payload);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> update(@PathVariable Long id,
                                              @RequestBody CotizacionRequest payload) {
        return cotizacionService.update(id, payload);
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<ApiResponse> cambiarEstado(@PathVariable Long id,
                                                     @RequestParam(name = "estado") String estado) {
        return cotizacionService.cambiarEstado(id, estado);
    }

    @PostMapping("/{id}/duplicar")
    public ResponseEntity<ApiResponse> duplicar(@PathVariable Long id) {
        return cotizacionService.duplicar(id);
    }

    @DeleteMapping("/{id}")
    @RequiereRol({Rol.SUPERADMIN, Rol.ADMIN})
    public ResponseEntity<ApiResponse> delete(@PathVariable Long id) {
        return cotizacionService.delete(id);
    }
}
