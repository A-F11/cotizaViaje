package utez.edu.mx.cotizaviaje.modules.cotizaciones;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import utez.edu.mx.cotizaviaje.kernel.ApiResponse;
import utez.edu.mx.cotizaviaje.modules.clientes.Cliente;
import utez.edu.mx.cotizaviaje.modules.clientes.ClienteRepository;
import utez.edu.mx.cotizaviaje.modules.cotizaciones.dto.CotizacionRequest;
import utez.edu.mx.cotizaviaje.modules.cotizaciones.dto.CotizacionResponse;
import utez.edu.mx.cotizaviaje.modules.cotizaciones.dto.ItemRequest;
import utez.edu.mx.cotizaviaje.modules.cotizaciones.dto.ItemResponse;
import utez.edu.mx.cotizaviaje.utils.Dinero;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
@AllArgsConstructor
public class CotizacionService {
    private final CotizacionRepository cotizacionRepository;
    private final ClienteRepository clienteRepository;

    private ResponseEntity<ApiResponse> responder(String message, Object data, HttpStatus status) {
        return new ResponseEntity<>(new ApiResponse(message, data, status.isError(), status), status);
    }

    public CotizacionResponse aDto(Cotizacion cotizacion) {
        BigDecimal subtotal = Dinero.subtotal(cotizacion);
        BigDecimal margen = Dinero.porcentaje(subtotal, cotizacion.getMargenPct());
        BigDecimal base = subtotal.add(margen);
        BigDecimal iva = Dinero.porcentaje(base, cotizacion.getIvaPct());
        BigDecimal total = base.add(iva);

        int pax = (cotizacion.getAdultos() == null ? 0 : cotizacion.getAdultos())
                + (cotizacion.getMenores() == null ? 0 : cotizacion.getMenores());

        boolean vencida = cotizacion.getEstado() == EstadoCotizacion.ENVIADA
                && cotizacion.getFechaValidez() != null
                && cotizacion.getFechaValidez().isBefore(LocalDate.now());

        List<ItemResponse> items = cotizacion.getItems().stream()
                .map(item -> new ItemResponse(
                        item.getId(),
                        item.getServicioId(),
                        item.getDescripcion(),
                        item.getCantidad(),
                        item.getCostoUnitario(),
                        Dinero.totalLinea(item.getCantidad(), item.getCostoUnitario())))
                .toList();

        return new CotizacionResponse(
                cotizacion.getId(),
                cotizacion.getFolio(),
                cotizacion.getCliente().getId(),
                cotizacion.getCliente().getNombre(),
                cotizacion.getCliente().getEmpresa(),
                cotizacion.getDestino(),
                cotizacion.getFechaInicio(),
                cotizacion.getFechaFin(),
                cotizacion.getAdultos(),
                cotizacion.getMenores(),
                cotizacion.getEstado().name(),
                vencida,
                cotizacion.getMargenPct(),
                cotizacion.getIvaPct(),
                subtotal,
                margen,
                iva,
                total,
                Dinero.porPersona(total, pax),
                cotizacion.getNotas(),
                cotizacion.getFechaValidez(),
                cotizacion.getProximoSeguimiento(),
                cotizacion.getToken(),
                items,
                cotizacion.getCreadoEn());
    }

    private String validar(CotizacionRequest payload) {
        if (payload.clienteId() == null) {
            return "Selecciona un cliente";
        }
        if (payload.destino() == null || payload.destino().isBlank()) {
            return "El destino es obligatorio";
        }
        if (payload.fechaInicio() == null || payload.fechaFin() == null) {
            return "Las fechas son obligatorias";
        }
        if (payload.fechaFin().isBefore(payload.fechaInicio())) {
            return "La fecha de regreso no puede ser antes de la salida";
        }
        if (payload.adultos() == null || payload.adultos() < 1) {
            return "Debe haber al menos un adulto";
        }
        if (payload.margenPct() != null && (payload.margenPct().compareTo(BigDecimal.ZERO) < 0
                || payload.margenPct().compareTo(Dinero.CIEN) > 0)) {
            return "El margen debe estar entre 0 y 100";
        }
        if (payload.ivaPct() != null && (payload.ivaPct().compareTo(BigDecimal.ZERO) < 0
                || payload.ivaPct().compareTo(Dinero.CIEN) > 0)) {
            return "El IVA debe estar entre 0 y 100";
        }
        if (payload.items() != null) {
            for (ItemRequest item : payload.items()) {
                if (item.descripcion() == null || item.descripcion().isBlank()) {
                    return "Cada línea necesita una descripción";
                }
                if (item.cantidad() == null || item.cantidad() < 1) {
                    return "Cada línea necesita una cantidad mayor a cero";
                }
                if (item.costoUnitario() == null || item.costoUnitario().compareTo(BigDecimal.ZERO) < 0) {
                    return "Cada línea necesita un costo válido";
                }
            }
        }
        return null;
    }

    private String generarFolio() {
        int year = LocalDate.now().getYear();
        long consecutivo = cotizacionRepository.count() + 1;
        String folio;
        do {
            folio = String.format("COT-%d-%03d", year, consecutivo++);
        } while (cotizacionRepository.existsByFolio(folio));
        return folio;
    }

    private void aplicarItems(Cotizacion cotizacion, CotizacionRequest payload) {
        cotizacion.getItems().clear();
        if (payload.items() == null) {
            return;
        }
        for (ItemRequest item : payload.items()) {
            CotizacionItem nuevo = new CotizacionItem();
            nuevo.setServicioId(item.servicioId());
            nuevo.setDescripcion(item.descripcion().trim());
            nuevo.setCantidad(item.cantidad());
            nuevo.setCostoUnitario(item.costoUnitario().setScale(2, java.math.RoundingMode.HALF_UP));
            cotizacion.agregarItem(nuevo);
        }
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse> findAll(String estado, String q) {
        EstadoCotizacion filtro = null;

        if (estado != null && !estado.isBlank() && !"TODAS".equalsIgnoreCase(estado)) {
            try {
                filtro = EstadoCotizacion.valueOf(estado.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ex) {
                return responder("Estado inválido", null, HttpStatus.BAD_REQUEST);
            }
        }

        String texto = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        EstadoCotizacion estadoFinal = filtro;

        List<CotizacionResponse> resultado = cotizacionRepository.findAllByOrderByCreadoEnDesc().stream()
                .map(this::aDto)
                .filter(cot -> estadoFinal == null || cot.estado().equals(estadoFinal.name()))
                .filter(cot -> texto.isEmpty()
                        || cot.folio().toLowerCase(Locale.ROOT).contains(texto)
                        || cot.destino().toLowerCase(Locale.ROOT).contains(texto)
                        || cot.clienteNombre().toLowerCase(Locale.ROOT).contains(texto))
                .toList();

        return responder("Operación exitosa", resultado, HttpStatus.OK);
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse> findById(Long id) {
        Optional<Cotizacion> encontrada = cotizacionRepository.findById(id);
        return encontrada
                .map(cotizacion -> responder("Operación exitosa", aDto(cotizacion), HttpStatus.OK))
                .orElseGet(() -> responder("Cotización no encontrada", null, HttpStatus.NOT_FOUND));
    }

    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<ApiResponse> save(CotizacionRequest payload) {
        String error = validar(payload);
        if (error != null) {
            return responder(error, null, HttpStatus.BAD_REQUEST);
        }

        Optional<Cliente> cliente = clienteRepository.findById(payload.clienteId());
        if (cliente.isEmpty()) {
            return responder("Cliente no encontrado", null, HttpStatus.NOT_FOUND);
        }

        Cotizacion cotizacion = new Cotizacion();
        cotizacion.setFolio(generarFolio());
        cotizacion.setCliente(cliente.get());
        cotizacion.setDestino(payload.destino().trim());
        cotizacion.setFechaInicio(payload.fechaInicio());
        cotizacion.setFechaFin(payload.fechaFin());
        cotizacion.setAdultos(payload.adultos());
        cotizacion.setMenores(payload.menores() == null ? 0 : payload.menores());
        cotizacion.setEstado(EstadoCotizacion.BORRADOR);
        cotizacion.setMargenPct(payload.margenPct() == null ? new BigDecimal("15") : payload.margenPct());
        cotizacion.setIvaPct(payload.ivaPct() == null ? new BigDecimal("16") : payload.ivaPct());
        cotizacion.setNotas(payload.notas());
        cotizacion.setProximoSeguimiento(payload.proximoSeguimiento());
        int validez = payload.validezDias() == null || payload.validezDias() < 1 ? 15 : payload.validezDias();
        cotizacion.setFechaValidez(LocalDate.now().plusDays(validez));
        cotizacion.setToken(UUID.randomUUID().toString());
        aplicarItems(cotizacion, payload);

        Cotizacion guardada = cotizacionRepository.save(cotizacion);
        return responder("Cotización creada", aDto(guardada), HttpStatus.CREATED);
    }

    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<ApiResponse> update(Long id, CotizacionRequest payload) {
        Optional<Cotizacion> encontrada = cotizacionRepository.findById(id);
        if (encontrada.isEmpty()) {
            return responder("Cotización no encontrada", null, HttpStatus.NOT_FOUND);
        }

        String error = validar(payload);
        if (error != null) {
            return responder(error, null, HttpStatus.BAD_REQUEST);
        }

        Cotizacion cotizacion = encontrada.get();
        if (cotizacion.getEstado() == EstadoCotizacion.GANADA || cotizacion.getEstado() == EstadoCotizacion.PERDIDA) {
            return responder("No se puede editar una cotización cerrada", null, HttpStatus.CONFLICT);
        }

        Optional<Cliente> cliente = clienteRepository.findById(payload.clienteId());
        if (cliente.isEmpty()) {
            return responder("Cliente no encontrado", null, HttpStatus.NOT_FOUND);
        }

        cotizacion.setCliente(cliente.get());
        cotizacion.setDestino(payload.destino().trim());
        cotizacion.setFechaInicio(payload.fechaInicio());
        cotizacion.setFechaFin(payload.fechaFin());
        cotizacion.setAdultos(payload.adultos());
        cotizacion.setMenores(payload.menores() == null ? 0 : payload.menores());
        cotizacion.setMargenPct(payload.margenPct() == null ? new BigDecimal("15") : payload.margenPct());
        cotizacion.setIvaPct(payload.ivaPct() == null ? new BigDecimal("16") : payload.ivaPct());
        cotizacion.setNotas(payload.notas());
        cotizacion.setProximoSeguimiento(payload.proximoSeguimiento());
        if (payload.validezDias() != null && payload.validezDias() > 0) {
            cotizacion.setFechaValidez(LocalDate.now().plusDays(payload.validezDias()));
        }
        aplicarItems(cotizacion, payload);

        return responder("Cotización actualizada", aDto(cotizacionRepository.save(cotizacion)), HttpStatus.OK);
    }

    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<ApiResponse> cambiarEstado(Long id, String estado) {
        Optional<Cotizacion> encontrada = cotizacionRepository.findById(id);
        if (encontrada.isEmpty()) {
            return responder("Cotización no encontrada", null, HttpStatus.NOT_FOUND);
        }

        EstadoCotizacion nuevo;
        try {
            nuevo = EstadoCotizacion.valueOf(estado.trim().toUpperCase(Locale.ROOT));
        } catch (Exception ex) {
            return responder("Estado inválido", null, HttpStatus.BAD_REQUEST);
        }

        Cotizacion cotizacion = encontrada.get();
        EstadoCotizacion actual = cotizacion.getEstado();

        boolean permitido = (actual == EstadoCotizacion.BORRADOR && nuevo == EstadoCotizacion.ENVIADA)
                || (actual == EstadoCotizacion.ENVIADA
                    && (nuevo == EstadoCotizacion.GANADA || nuevo == EstadoCotizacion.PERDIDA))
                || ((actual == EstadoCotizacion.GANADA || actual == EstadoCotizacion.PERDIDA)
                    && nuevo == EstadoCotizacion.ENVIADA);

        if (!permitido) {
            return responder("Transición de estado no permitida", null, HttpStatus.CONFLICT);
        }

        cotizacion.setEstado(nuevo);
        return responder("Estado actualizado", aDto(cotizacionRepository.save(cotizacion)), HttpStatus.OK);
    }

    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<ApiResponse> duplicar(Long id) {
        Optional<Cotizacion> encontrada = cotizacionRepository.findById(id);
        if (encontrada.isEmpty()) {
            return responder("Cotización no encontrada", null, HttpStatus.NOT_FOUND);
        }

        Cotizacion original = encontrada.get();
        Cotizacion copia = new Cotizacion();
        copia.setFolio(generarFolio());
        copia.setCliente(original.getCliente());
        copia.setDestino(original.getDestino());
        copia.setFechaInicio(original.getFechaInicio());
        copia.setFechaFin(original.getFechaFin());
        copia.setAdultos(original.getAdultos());
        copia.setMenores(original.getMenores());
        copia.setEstado(EstadoCotizacion.BORRADOR);
        copia.setMargenPct(original.getMargenPct());
        copia.setIvaPct(original.getIvaPct());
        copia.setNotas(original.getNotas());
        copia.setProximoSeguimiento(original.getProximoSeguimiento());
        copia.setFechaValidez(LocalDate.now().plusDays(15));
        copia.setToken(UUID.randomUUID().toString());

        for (CotizacionItem item : original.getItems()) {
            CotizacionItem nuevo = new CotizacionItem();
            nuevo.setServicioId(item.getServicioId());
            nuevo.setDescripcion(item.getDescripcion());
            nuevo.setCantidad(item.getCantidad());
            nuevo.setCostoUnitario(item.getCostoUnitario());
            copia.agregarItem(nuevo);
        }

        return responder("Cotización duplicada", aDto(cotizacionRepository.save(copia)), HttpStatus.CREATED);
    }

    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<ApiResponse> delete(Long id) {
        Optional<Cotizacion> encontrada = cotizacionRepository.findById(id);
        if (encontrada.isEmpty()) {
            return responder("Cotización no encontrada", null, HttpStatus.NOT_FOUND);
        }

        if (encontrada.get().getEstado() != EstadoCotizacion.BORRADOR) {
            return responder("Solo se pueden eliminar cotizaciones en borrador", null, HttpStatus.CONFLICT);
        }

        cotizacionRepository.delete(encontrada.get());
        return responder("Cotización eliminada", null, HttpStatus.OK);
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse> publica(String token) {
        Optional<Cotizacion> encontrada = cotizacionRepository.findByToken(token);

        if (encontrada.isEmpty() || encontrada.get().getEstado() == EstadoCotizacion.BORRADOR) {
            return responder("Cotización no disponible", null, HttpStatus.NOT_FOUND);
        }

        return responder("Operación exitosa", aDto(encontrada.get()), HttpStatus.OK);
    }

    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<ApiResponse> responderPublica(String token, boolean aceptada) {
        Optional<Cotizacion> encontrada = cotizacionRepository.findByToken(token);

        if (encontrada.isEmpty() || encontrada.get().getEstado() == EstadoCotizacion.BORRADOR) {
            return responder("Cotización no disponible", null, HttpStatus.NOT_FOUND);
        }

        Cotizacion cotizacion = encontrada.get();
        if (cotizacion.getEstado() != EstadoCotizacion.ENVIADA) {
            return responder("Esta cotización ya fue respondida", null, HttpStatus.CONFLICT);
        }

        if (cotizacion.getFechaValidez() != null && cotizacion.getFechaValidez().isBefore(LocalDate.now())) {
            return responder("La cotización está vencida", null, HttpStatus.CONFLICT);
        }

        cotizacion.setEstado(aceptada ? EstadoCotizacion.GANADA : EstadoCotizacion.PERDIDA);
        return responder(aceptada ? "¡Cotización aceptada!" : "Cotización rechazada",
                aDto(cotizacionRepository.save(cotizacion)), HttpStatus.OK);
    }
}
