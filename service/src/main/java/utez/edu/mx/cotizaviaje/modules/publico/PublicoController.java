package utez.edu.mx.cotizaviaje.modules.publico;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import utez.edu.mx.cotizaviaje.kernel.ApiResponse;
import utez.edu.mx.cotizaviaje.modules.cotizaciones.CotizacionService;
import utez.edu.mx.cotizaviaje.modules.cotizaciones.dto.RespuestaPublicaRequest;

@RestController
@RequestMapping("/api/publico")
@AllArgsConstructor
public class PublicoController {
    private final CotizacionService cotizacionService;

    @GetMapping("/{token}")
    public ResponseEntity<ApiResponse> ver(@PathVariable String token) {
        return cotizacionService.publica(token);
    }

    @PostMapping("/{token}/respuesta")
    public ResponseEntity<ApiResponse> responder(@PathVariable String token,
                                                 @RequestBody RespuestaPublicaRequest payload) {
        return cotizacionService.responderPublica(token, payload.aceptada());
    }
}
