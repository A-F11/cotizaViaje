package utez.edu.mx.cotizaviaje.utils;

import utez.edu.mx.cotizaviaje.modules.cotizaciones.Cotizacion;
import utez.edu.mx.cotizaviaje.modules.cotizaciones.CotizacionItem;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Dinero {
    public static final BigDecimal CIEN = new BigDecimal("100");
    public static final BigDecimal CERO = new BigDecimal("0.00");

    private Dinero() {
    }

    public static BigDecimal totalLinea(Integer cantidad, BigDecimal costoUnitario) {
        if (cantidad == null || costoUnitario == null) {
            return CERO;
        }
        return costoUnitario.multiply(BigDecimal.valueOf(cantidad)).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal subtotal(Cotizacion cotizacion) {
        return cotizacion.getItems().stream()
                .map(item -> totalLinea(item.getCantidad(), item.getCostoUnitario()))
                .reduce(CERO, BigDecimal::add);
    }

    public static BigDecimal porcentaje(BigDecimal base, BigDecimal pct) {
        if (base == null || pct == null) {
            return CERO;
        }
        return base.multiply(pct).divide(CIEN, 2, RoundingMode.HALF_UP);
    }

    public static BigDecimal porPersona(BigDecimal total, int pax) {
        int personas = Math.max(pax, 1);
        return total.divide(BigDecimal.valueOf(personas), 2, RoundingMode.HALF_UP);
    }
}
