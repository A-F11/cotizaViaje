package utez.edu.mx.cotizaviaje.modules.usuarios;

import utez.edu.mx.cotizaviaje.modules.auth.Rol;

public record UsuarioResponse(
        Long id,
        String username,
        String nombre,
        Rol rol
) {
}
