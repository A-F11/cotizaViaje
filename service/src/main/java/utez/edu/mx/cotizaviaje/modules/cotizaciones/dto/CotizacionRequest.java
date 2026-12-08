package utez.edu.mx.cotizaviaje.modules.cotizaciones.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CotizacionRequest(
        Long clienteId,
        String destino,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        Integer adultos,
        Integer menores,
        BigDecimal margenPct,
        BigDecimal ivaPct,
        Integer validezDias,
        String notas,
        LocalDate proximoSeguimiento,
        List<ItemRequest> items
) {
}
