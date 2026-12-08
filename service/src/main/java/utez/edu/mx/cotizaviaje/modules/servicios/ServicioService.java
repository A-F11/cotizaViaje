package utez.edu.mx.cotizaviaje.modules.servicios;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import utez.edu.mx.cotizaviaje.kernel.ApiResponse;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@AllArgsConstructor
public class ServicioService {
    private final ServicioRepository servicioRepository;

    private ResponseEntity<ApiResponse> responder(String message, Object data, HttpStatus status) {
        return new ResponseEntity<>(new ApiResponse(message, data, status.isError(), status), status);
    }

    private boolean datosInvalidos(ServicioRequest payload) {
        return payload.descripcion() == null
                || payload.descripcion().isBlank()
                || payload.tipo() == null
                || payload.unidad() == null
                || payload.costo() == null
                || payload.costo().compareTo(BigDecimal.ZERO) < 0;
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse> findAll() {
        return responder("Operación exitosa", servicioRepository.findAllByOrderByTipoAscDescripcionAsc(), HttpStatus.OK);
    }

    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<ApiResponse> save(ServicioRequest payload) {
        if (datosInvalidos(payload)) {
            return responder("Completa tipo, descripción, costo y unidad", null, HttpStatus.BAD_REQUEST);
        }

        Servicio servicio = new Servicio();
        servicio.setTipo(payload.tipo());
        servicio.setProveedor(payload.proveedor());
        servicio.setDescripcion(payload.descripcion().trim());
        servicio.setCosto(payload.costo());
        servicio.setUnidad(payload.unidad());
        servicio.setActivo(payload.activo() == null || payload.activo());

        return responder("Servicio registrado", servicioRepository.save(servicio), HttpStatus.CREATED);
    }

    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<ApiResponse> update(Long id, ServicioRequest payload) {
        Optional<Servicio> encontrado = servicioRepository.findById(id);

        if (encontrado.isEmpty()) {
            return responder("Servicio no encontrado", null, HttpStatus.NOT_FOUND);
        }

        if (datosInvalidos(payload)) {
            return responder("Completa tipo, descripción, costo y unidad", null, HttpStatus.BAD_REQUEST);
        }

        Servicio servicio = encontrado.get();
        servicio.setTipo(payload.tipo());
        servicio.setProveedor(payload.proveedor());
        servicio.setDescripcion(payload.descripcion().trim());
        servicio.setCosto(payload.costo());
        servicio.setUnidad(payload.unidad());

        if (payload.activo() != null) {
            servicio.setActivo(payload.activo());
        }

        return responder("Servicio actualizado", servicioRepository.save(servicio), HttpStatus.OK);
    }

    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<ApiResponse> desactivar(Long id) {
        Optional<Servicio> encontrado = servicioRepository.findById(id);

        if (encontrado.isEmpty()) {
            return responder("Servicio no encontrado", null, HttpStatus.NOT_FOUND);
        }

        Servicio servicio = encontrado.get();
        servicio.setActivo(!Boolean.TRUE.equals(servicio.getActivo()));

        return responder("Estado del servicio actualizado", servicioRepository.save(servicio), HttpStatus.OK);
    }
}
