package utez.edu.mx.cotizaviaje.modules.dashboard;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import utez.edu.mx.cotizaviaje.kernel.ApiResponse;
import utez.edu.mx.cotizaviaje.modules.cotizaciones.CotizacionRepository;
import utez.edu.mx.cotizaviaje.modules.cotizaciones.CotizacionService;
import utez.edu.mx.cotizaviaje.modules.cotizaciones.dto.CotizacionResponse;
import utez.edu.mx.cotizaviaje.utils.Dinero;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;

@Service
@AllArgsConstructor
public class DashboardService {
    private final CotizacionRepository cotizacionRepository;
    private final CotizacionService cotizacionService;

    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse> resumen() {
        List<CotizacionResponse> todas = cotizacionRepository.findAllByOrderByCreadoEnDesc().stream()
                .map(cotizacionService::aDto)
                .toList();

        long borradores = todas.stream().filter(c -> "BORRADOR".equals(c.estado())).count();
        long enviadas = todas.stream().filter(c -> "ENVIADA".equals(c.estado())).count();
        long ganadas = todas.stream().filter(c -> "GANADA".equals(c.estado())).count();
        long perdidas = todas.stream().filter(c -> "PERDIDA".equals(c.estado())).count();

        BigDecimal pipeline = todas.stream()
                .filter(c -> "ENVIADA".equals(c.estado()))
                .map(CotizacionResponse::total)
                .reduce(Dinero.CERO, BigDecimal::add);

        YearMonth mes = YearMonth.now();
        BigDecimal ganadoMes = todas.stream()
                .filter(c -> "GANADA".equals(c.estado()))
                .filter(c -> c.creadoEn() != null && YearMonth.from(c.creadoEn()).equals(mes))
                .map(CotizacionResponse::total)
                .reduce(Dinero.CERO, BigDecimal::add);

        BigDecimal conversion = ganadas + perdidas == 0
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(ganadas * 100)
                    .divide(BigDecimal.valueOf(ganadas + perdidas), 1, java.math.RoundingMode.HALF_UP);

        LocalDate hoy = LocalDate.now();
        List<CotizacionResponse> seguimientos = todas.stream()
                .filter(c -> "ENVIADA".equals(c.estado()) && !c.vencida())
                .filter(c -> c.proximoSeguimiento() != null && !c.proximoSeguimiento().isAfter(hoy))
                .sorted(Comparator.comparing(CotizacionResponse::proximoSeguimiento))
                .toList();

        DashboardResponse body = new DashboardResponse(
                new DashboardResponse.Stats(borradores, enviadas, ganadas, perdidas,
                        pipeline, ganadoMes, conversion),
                todas.stream().limit(5).toList(),
                seguimientos);

        return new ResponseEntity<>(new ApiResponse("Operación exitosa", body, false, HttpStatus.OK), HttpStatus.OK);
    }
}
