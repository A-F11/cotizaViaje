package utez.edu.mx.cotizaviaje.modules.clientes;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import utez.edu.mx.cotizaviaje.kernel.ApiResponse;
import utez.edu.mx.cotizaviaje.modules.cotizaciones.CotizacionRepository;

import java.util.Optional;

@Service
@AllArgsConstructor
public class ClienteService {
    private final ClienteRepository clienteRepository;
    private final CotizacionRepository cotizacionRepository;

    private ResponseEntity<ApiResponse> responder(String message, Object data, HttpStatus status) {
        return new ResponseEntity<>(new ApiResponse(message, data, status.isError(), status), status);
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse> findAll() {
        return responder("Operación exitosa", clienteRepository.findAllByOrderByNombreAsc(), HttpStatus.OK);
    }

    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<ApiResponse> save(ClienteRequest payload) {
        if (payload.nombre() == null || payload.nombre().isBlank()) {
            return responder("El nombre del cliente es obligatorio", null, HttpStatus.BAD_REQUEST);
        }

        Cliente cliente = new Cliente();
        aplicar(cliente, payload);

        return responder("Cliente registrado", clienteRepository.save(cliente), HttpStatus.CREATED);
    }

    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<ApiResponse> update(Long id, ClienteRequest payload) {
        Optional<Cliente> encontrado = clienteRepository.findById(id);

        if (encontrado.isEmpty()) {
            return responder("Cliente no encontrado", null, HttpStatus.NOT_FOUND);
        }

        if (payload.nombre() == null || payload.nombre().isBlank()) {
            return responder("El nombre del cliente es obligatorio", null, HttpStatus.BAD_REQUEST);
        }

        Cliente cliente = encontrado.get();
        aplicar(cliente, payload);

        return responder("Cliente actualizado", clienteRepository.save(cliente), HttpStatus.OK);
    }

    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<ApiResponse> delete(Long id) {
        if (!clienteRepository.existsById(id)) {
            return responder("Cliente no encontrado", null, HttpStatus.NOT_FOUND);
        }

        if (cotizacionRepository.existsByClienteId(id)) {
            return responder("El cliente tiene cotizaciones y no se puede eliminar", null, HttpStatus.CONFLICT);
        }

        clienteRepository.deleteById(id);
        return responder("Cliente eliminado", null, HttpStatus.OK);
    }

    private void aplicar(Cliente cliente, ClienteRequest payload) {
        cliente.setNombre(payload.nombre().trim());
        cliente.setEmpresa(payload.empresa());
        cliente.setEmail(payload.email());
        cliente.setTelefono(payload.telefono());
        cliente.setNotas(payload.notas());
    }
}
