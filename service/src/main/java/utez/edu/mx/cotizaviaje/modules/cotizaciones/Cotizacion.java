package utez.edu.mx.cotizaviaje.modules.cotizaciones;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import utez.edu.mx.cotizaviaje.modules.clientes.Cliente;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cotizaciones")
@Data
@NoArgsConstructor
public class Cotizacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "folio", nullable = false, unique = true, length = 20)
    private String folio;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @Column(name = "destino", nullable = false, length = 120)
    private String destino;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(name = "adultos", nullable = false)
    private Integer adultos;

    @Column(name = "menores", nullable = false)
    private Integer menores;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoCotizacion estado = EstadoCotizacion.BORRADOR;

    @Column(name = "margen_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal margenPct;

    @Column(name = "iva_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal ivaPct;

    @Column(name = "fecha_validez", nullable = false)
    private LocalDate fechaValidez;

    @Column(name = "proximo_seguimiento")
    private LocalDate proximoSeguimiento;

    @Column(name = "notas", length = 500)
    private String notas;

    @Column(name = "token", nullable = false, unique = true, length = 36)
    private String token;

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn;

    @Column(name = "actualizado_en")
    private LocalDateTime actualizadoEn;

    @OneToMany(mappedBy = "cotizacion", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<CotizacionItem> items = new ArrayList<>();

    public void agregarItem(CotizacionItem item) {
        item.setCotizacion(this);
        items.add(item);
    }

    @PrePersist
    public void prePersist() {
        if (creadoEn == null) {
            creadoEn = LocalDateTime.now();
        }
        actualizadoEn = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        actualizadoEn = LocalDateTime.now();
    }
}
