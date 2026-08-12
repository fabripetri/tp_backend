package tp_backend_v1.trasladoService.gmaps;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tp_backend_v1.trasladoService.gmaps.dtos.RutaDetalladaDto;
import tp_backend_v1.trasladoService.gmaps.dtos.RutaRequestDto;

@RestController
@RequestMapping("/gmaps")
public class GmapsController {

    private final GmapsRoutingService routingService;

    public GmapsController(GmapsRoutingService routingService) {
        this.routingService = routingService;
    }

    @PostMapping("/ruta")
    public ResponseEntity<?> calcularRuta(@RequestBody RutaRequestDto request) {
        try {
            if (request.getWaypoints() == null || request.getWaypoints().isEmpty()) {
                return ResponseEntity.badRequest().body("La lista de waypoints (depósitos) no puede estar vacía.");
            }

            RutaDetalladaDto resp = routingService.calcularRutaOptimizada(request);
            return ResponseEntity.ok(resp);
        } catch (IllegalStateException ise) {
            return ResponseEntity.status(HttpStatus.PRECONDITION_FAILED).body(ise.getMessage());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body("Error al consultar Google Maps: " + ex.getMessage());
        }
    }
}
