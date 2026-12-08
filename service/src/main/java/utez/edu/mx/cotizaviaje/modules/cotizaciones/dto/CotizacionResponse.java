package utez.edu.mx.cotizaviaje.modules.cotizaciones.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record CotizacionResponse(
        Long id,
        String folio,
        Long clienteId,
        String clienteNombre,
        String clienteEmpresa,
        String destino,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        Integer adultos,
        Integer menores,
        String estado,
        boolean vencida,
        BigDecimal margenPct,
        BigDecimal ivaPct,
        BigDecimal subtotal,
        BigDecimal margen,
        BigDecimal iva,
        BigDecimal total,
        BigDecimal precioPersona,
        String notas,
        LocalDate fechaValidez,
        LocalDate proximoSeguimiento,
        String token,
        List<ItemResponse> items,
        LocalDateTime creadoEn
) {
}
