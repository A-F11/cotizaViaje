package utez.edu.mx.cotizaviaje.modules.cotizaciones.dto;

import java.math.BigDecimal;

public record ItemRequest(
        Long servicioId,
        String descripcion,
        Integer cantidad,
        BigDecimal costoUnitario
) {
}
