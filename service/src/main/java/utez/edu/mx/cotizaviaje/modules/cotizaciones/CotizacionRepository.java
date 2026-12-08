package utez.edu.mx.cotizaviaje.modules.cotizaciones;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CotizacionRepository extends JpaRepository<Cotizacion, Long> {
    List<Cotizacion> findAllByOrderByCreadoEnDesc();

    Optional<Cotizacion> findByToken(String token);

    boolean existsByClienteId(Long clienteId);

    boolean existsByFolio(String folio);
}
