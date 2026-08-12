package tp_backend_v1.solicitudesService.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tp_backend_v1.solicitudesService.dtos.*; // Importa todos tus DTOs
import tp_backend_v1.solicitudesService.services.GestorSolicitudesService;

import java.util.List;

@RestController
@RequestMapping("/solicitudes")
public class SolicitudesController {

    private final GestorSolicitudesService gestorSolicitudesService;

    @Autowired
    public SolicitudesController(GestorSolicitudesService gestorSolicitudesService) {
        this.gestorSolicitudesService = gestorSolicitudesService;
    }

    @PostMapping
    public ResponseEntity<SolicitudDto> crearSolicitud(@RequestBody CrearSolicitudDto crearSolicitudDto) {
        SolicitudDto nuevaSolicitud = gestorSolicitudesService.crearSolicitud(crearSolicitudDto);
        return new ResponseEntity<>(nuevaSolicitud, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SolicitudDto> obtenerDetallesSolicitud(@PathVariable Long id) {
        // 1. LLAMADA REAL AL SERVICIO
        SolicitudDto solicitud = gestorSolicitudesService.obtenerSolicitudPorId(id);

        // 2. Retornar el DTO con datos reales
        return ResponseEntity.ok(solicitud);
    }

    @GetMapping
    public ResponseEntity<List<SolicitudDto>> listarSolicitudes(
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) Long estadoId,
            @RequestParam(required = false) String fechaDesde, // Formato YYYY-MM-DD
            @RequestParam(required = false) String fechaHasta) {
        List<SolicitudDto> solicitudes = gestorSolicitudesService.listarSolicitudesConFiltros(clienteId, estadoId,
                fechaDesde, fechaHasta);
        return ResponseEntity.ok(solicitudes);
    }

    @GetMapping("/por-contenedor/{contenedorId}")
    public ResponseEntity<SolicitudDto> obtenerSolicitudPorContenedor(@PathVariable Long contenedorId) {
        SolicitudDto solicitud = gestorSolicitudesService.obtenerSolicitudPorContenedor(contenedorId);
        return ResponseEntity.ok(solicitud);
    }

    @GetMapping("/{id}/estado-actual")
    public ResponseEntity<EstadoSolicitudDto> consultarEstadoActual(@PathVariable Long id) {
        EstadoSolicitudDto estadoActual = gestorSolicitudesService.consultarEstadoActual(id);
        return ResponseEntity.ok(estadoActual);
    }

    @PatchMapping("/{id}/finalizacion")
    public ResponseEntity<SolicitudDto> actualizarCostosYTiempos(
            @PathVariable Long id,
            @RequestBody FinalizarSolicitudDto finalizarSolicitudDto) {
        SolicitudDto solicitudActualizada = gestorSolicitudesService.finalizarSolicitud(id, finalizarSolicitudDto);
        return ResponseEntity.ok(solicitudActualizada);
    }

    @PatchMapping("/{id}/programar")
    public ResponseEntity<SolicitudDto> programarSolicitud(
            @PathVariable Long id,
            @RequestBody ProgramarSolicitudDto programarSolicitudDto) {
        SolicitudDto solicitudActualizada = gestorSolicitudesService.programarSolicitud(id, programarSolicitudDto);
        return ResponseEntity.ok(solicitudActualizada);
    }

    @PatchMapping("/{id}/en-transito")
    public ResponseEntity<Void> marcarEnTransito(@PathVariable Long id) {
        gestorSolicitudesService.marcarEnTransito(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/historial-estados")
    public ResponseEntity<HistorialEstadoSolicitudDto> agregarEstado(
            @PathVariable Long id,
            @RequestBody CrearHistorialDto crearHistorialDto) {
        HistorialEstadoSolicitudDto nuevoHistorial = gestorSolicitudesService.agregarEstadoAHistorial(id,
                crearHistorialDto);
        return new ResponseEntity<>(nuevoHistorial, HttpStatus.CREATED);
    }

    @GetMapping("/{id}/historial-estados")
    public ResponseEntity<List<HistorialEstadoSolicitudDto>> obtenerHistorialDeEstados(@PathVariable Long id) {
        List<HistorialEstadoSolicitudDto> historial = gestorSolicitudesService.obtenerHistorialDeEstados(id);
        return ResponseEntity.ok(historial);
    }

    @PostMapping("/estados")
    public ResponseEntity<EstadoSolicitudDto> crearEstadoSolicitud(@RequestBody EstadoSolicitudDto estadoDto) {
        EstadoSolicitudDto nuevoEstado = gestorSolicitudesService.crearEstadoSolicitud(estadoDto);
        return new ResponseEntity<>(nuevoEstado, HttpStatus.CREATED);
    }

    @GetMapping("/estados")
    public ResponseEntity<List<EstadoSolicitudDto>> listarEstadosSolicitud() {
        List<EstadoSolicitudDto> estados = gestorSolicitudesService.listarEstadosSolicitud();
        return ResponseEntity.ok(estados);
    }


}
