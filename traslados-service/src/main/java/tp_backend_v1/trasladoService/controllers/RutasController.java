package tp_backend_v1.trasladoService.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tp_backend_v1.trasladoService.dtos.EstadoViajeContenedorDto;
import tp_backend_v1.trasladoService.dtos.RutaDto;
import tp_backend_v1.trasladoService.dtos.SolicitudDto;
import tp_backend_v1.trasladoService.dtos.SolicitudYTarifaDto;
import tp_backend_v1.trasladoService.services.GestorTrasladosService;

import java.util.List;

@RestController
@RequestMapping("/rutas")
public class RutasController {

    private final GestorTrasladosService gestorTrasladosService;

    @Autowired
    public RutasController(GestorTrasladosService gestorTrasladosService) {
        this.gestorTrasladosService = gestorTrasladosService;
    }

    @PostMapping("/calcular-tentativas")
    public ResponseEntity<Void> calcularRutasTentativas(@RequestBody SolicitudYTarifaDto solicitudYTarifaDto) {
        gestorTrasladosService.generarRutaParaSolicitud(solicitudYTarifaDto);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/solicitud/{solicitudId}")
    public ResponseEntity<List<RutaDto>> obtenerRutasPorSolicitud(@PathVariable Long solicitudId) {
        List<RutaDto> rutas = gestorTrasladosService.obtenerRutasPorSolicitud(solicitudId);
        return ResponseEntity.ok(rutas);
    }

    @PostMapping("/{idRuta}/asignar-a-solicitud/{idSolicitud}")
    public ResponseEntity<RutaDto> asignarRutaDefinitiva(
            @PathVariable Long idRuta,
            @PathVariable Long idSolicitud) {
        RutaDto rutaDefinitiva = gestorTrasladosService.asignarRutaDefinitiva(idSolicitud, idRuta);
        return ResponseEntity.ok(rutaDefinitiva);
    }

    @GetMapping("/seguimiento/contenedor/{idContenedor}")
    public ResponseEntity<EstadoViajeContenedorDto> obtenerEstadoContenedor(@PathVariable Long idContenedor) {
        EstadoViajeContenedorDto estado = gestorTrasladosService.obtenerEstadoActualContenedor(idContenedor);
        return ResponseEntity.ok(estado);
    }
}
