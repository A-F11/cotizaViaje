package utez.edu.mx.cotizaviaje.modules.cotizaciones.dto;

import java.math.BigDecimal;

public record ItemResponse(
        Long id,
        Long servicioId,
        String descripcion,
        Integer cantidad,
        BigDecimal costoUnitario,
        BigDecimal total
) {
}
