package utez.edu.mx.cotizaviaje.modules.dashboard;

import utez.edu.mx.cotizaviaje.modules.cotizaciones.dto.CotizacionResponse;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(
        Stats stats,
        List<CotizacionResponse> recientes,
        List<CotizacionResponse> seguimientos
) {
    public record Stats(
            long borradores,
            long enviadas,
            long ganadas,
            long perdidas,
            BigDecimal pipeline,
            BigDecimal ganadoMes,
            BigDecimal conversion
    ) {
    }
}
