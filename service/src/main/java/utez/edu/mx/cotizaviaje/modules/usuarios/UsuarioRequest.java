package utez.edu.mx.cotizaviaje.modules.usuarios;

import utez.edu.mx.cotizaviaje.modules.auth.Rol;

public record UsuarioRequest(
        String username,
        String password,
        String nombre,
        Rol rol
) {
}
