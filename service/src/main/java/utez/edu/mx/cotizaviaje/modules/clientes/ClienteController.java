package utez.edu.mx.cotizaviaje.modules.clientes;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import utez.edu.mx.cotizaviaje.kernel.ApiResponse;
import utez.edu.mx.cotizaviaje.kernel.RequiereRol;
import utez.edu.mx.cotizaviaje.modules.auth.Rol;

@RestController
@RequestMapping("/api/clientes")
@RequiereRol({Rol.SUPERADMIN, Rol.ADMIN, Rol.OPERADOR})
@AllArgsConstructor
public class ClienteController {
    private final ClienteService clienteService;

    @GetMapping("")
    public ResponseEntity<ApiResponse> findAll() {
        return clienteService.findAll();
    }

    @PostMapping("")
    @RequiereRol({Rol.SUPERADMIN, Rol.ADMIN})
    public ResponseEntity<ApiResponse> save(@RequestBody ClienteRequest payload) {
        return clienteService.save(payload);
    }

    @PutMapping("/{id}")
    @RequiereRol({Rol.SUPERADMIN, Rol.ADMIN})
    public ResponseEntity<ApiResponse> update(@PathVariable Long id, @RequestBody ClienteRequest payload) {
        return clienteService.update(id, payload);
    }

    @DeleteMapping("/{id}")
    @RequiereRol({Rol.SUPERADMIN, Rol.ADMIN})
    public ResponseEntity<ApiResponse> delete(@PathVariable Long id) {
        return clienteService.delete(id);
    }
}
