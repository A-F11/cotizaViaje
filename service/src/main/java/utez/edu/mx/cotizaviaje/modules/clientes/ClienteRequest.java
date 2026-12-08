package utez.edu.mx.cotizaviaje.modules.clientes;

public record ClienteRequest(
        String nombre,
        String empresa,
        String email,
        String telefono,
        String notas
) {
}
