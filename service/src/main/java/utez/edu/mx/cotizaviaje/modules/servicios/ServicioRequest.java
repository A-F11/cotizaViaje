package utez.edu.mx.cotizaviaje.modules.servicios;

import java.math.BigDecimal;

public record ServicioRequest(
        TipoServicio tipo,
        String proveedor,
        String descripcion,
        BigDecimal costo,
        UnidadServicio unidad,
        Boolean activo
) {
}
