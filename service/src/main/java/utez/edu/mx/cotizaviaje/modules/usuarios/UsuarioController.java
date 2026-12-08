package utez.edu.mx.cotizaviaje.modules.usuarios;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import utez.edu.mx.cotizaviaje.kernel.ApiResponse;
import utez.edu.mx.cotizaviaje.kernel.RequiereRol;
import utez.edu.mx.cotizaviaje.modules.auth.Rol;

@RestController
@RequestMapping("/api/usuarios")
@AllArgsConstructor
@RequiereRol(Rol.SUPERADMIN)
public class UsuarioController {
    private final UsuarioService usuarioService;

    @GetMapping("")
    public ResponseEntity<ApiResponse> findAll() {
        return usuarioService.findAll();
    }

    @PostMapping("")
    public ResponseEntity<ApiResponse> save(@RequestBody UsuarioRequest payload) {
        return usuarioService.save(payload);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> update(@PathVariable Long id, @RequestBody UsuarioRequest payload) {
        return usuarioService.update(id, payload);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> delete(@PathVariable Long id) {
        return usuarioService.delete(id);
    }
}
