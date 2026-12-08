package utez.edu.mx.cotizaviaje.modules.servicios;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "servicios")
@Data
@NoArgsConstructor
public class Servicio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 20)
    private TipoServicio tipo;

    @Column(name = "proveedor", length = 120)
    private String proveedor;

    @Column(name = "descripcion", nullable = false, length = 200)
    private String descripcion;

    @Column(name = "costo", nullable = false, precision = 12, scale = 2)
    private BigDecimal costo;

    @Enumerated(EnumType.STRING)
    @Column(name = "unidad", nullable = false, length = 20)
    private UnidadServicio unidad;

    @Column(name = "activo", nullable = false)
    private Boolean activo = true;
}
