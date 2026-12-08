package utez.edu.mx.cotizaviaje.utils;

import org.junit.jupiter.api.Test;
import utez.edu.mx.cotizaviaje.modules.cotizaciones.Cotizacion;
import utez.edu.mx.cotizaviaje.modules.cotizaciones.CotizacionItem;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DineroTest {

    @Test
    void totalLineaMultiplicaCantidadPorCosto() {
        assertThat(Dinero.totalLinea(3, new BigDecimal("120.50")))
                .isEqualByComparingTo("361.50");
    }

    @Test
    void totalLineaConDatosFaltantesEsCero() {
        assertThat(Dinero.totalLinea(null, new BigDecimal("10"))).isEqualByComparingTo("0.00");
        assertThat(Dinero.totalLinea(2, null)).isEqualByComparingTo("0.00");
    }

    @Test
    void porcentajeRedondeaADosDecimales() {
        assertThat(Dinero.porcentaje(new BigDecimal("1000.00"), new BigDecimal("15")))
                .isEqualByComparingTo("150.00");
        assertThat(Dinero.porcentaje(new BigDecimal("333.33"), new BigDecimal("16")))
                .isEqualByComparingTo("53.33");
    }

    @Test
    void porPersonaNuncaDivideEntreCero() {
        assertThat(Dinero.porPersona(new BigDecimal("100.00"), 4)).isEqualByComparingTo("25.00");
        assertThat(Dinero.porPersona(new BigDecimal("100.00"), 0)).isEqualByComparingTo("100.00");
    }

    @Test
    void subtotalSumaTodosLosItems() {
        Cotizacion cotizacion = new Cotizacion();
        CotizacionItem primero = new CotizacionItem();
        primero.setCantidad(2);
        primero.setCostoUnitario(new BigDecimal("100.00"));
        CotizacionItem segundo = new CotizacionItem();
        segundo.setCantidad(1);
        segundo.setCostoUnitario(new BigDecimal("250.50"));
        cotizacion.setItems(List.of(primero, segundo));

        assertThat(Dinero.subtotal(cotizacion)).isEqualByComparingTo("450.50");
    }
}
