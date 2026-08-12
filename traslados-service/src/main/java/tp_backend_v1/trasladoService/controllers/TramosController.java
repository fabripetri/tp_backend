package tp_backend_v1.trasladoService.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tp_backend_v1.trasladoService.dtos.*; // Importa todos tus DTOs de Tramo
import tp_backend_v1.trasladoService.services.GestorTrasladosService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/tramos")
public class TramosController {

    private final GestorTrasladosService gestorTrasladosService;

    @Autowired
    public TramosController(GestorTrasladosService gestorTrasladosService) {
        this.gestorTrasladosService = gestorTrasladosService;
    }

    // --- Endpoint para crear Estados de Tramo ---
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/estados")
    public ResponseEntity<EstadoTramoDto> crearEstadoTramo(@RequestBody EstadoTramoDto estadoTramoDto) {
        EstadoTramoDto nuevoEstado = gestorTrasladosService.crearEstadoTramo(estadoTramoDto);
        return new ResponseEntity<>(nuevoEstado, HttpStatus.CREATED);
    }

    /**
     * Crea uno o más tramos para una ruta.
     * @param crearTramoDto DTO con la información para crear el tramo.
     * @return El tramo recién creado.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<TramoDto> crearTramo(@RequestBody CrearTramoDto crearTramoDto) {
        TramoDto nuevoTramo = gestorTrasladosService.crearTramo(crearTramoDto);
        return new ResponseEntity<>(nuevoTramo, HttpStatus.CREATED);
    }

    /**
     * Obtiene los detalles completos de un tramo específico.
     * @param id El ID del tramo a buscar.
     * @return Los datos del tramo.
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'TRANSPORTISTA')")
    @GetMapping("/{id}")
    public ResponseEntity<TramoDetalleDto> obtenerDetallesTramo(@PathVariable Long id) {
        TramoDetalleDto tramo = gestorTrasladosService.obtenerTramoDetalladoPorId(id);
        return ResponseEntity.ok(tramo);
    }

    /**
     * Asignación de camión (compatibilidad antigua). Mantiene la ruta PATCH pero delega a la nueva lógica.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/camion")
    public ResponseEntity<TramoDto> asignarCamion(
            @PathVariable Long id,
            @RequestBody AsignarCamionDto asignarCamionDto) {
        TramoDto tramoActualizado = gestorTrasladosService.asignarCamionATramo(id, asignarCamionDto.getId_camion());
        return ResponseEntity.ok(tramoActualizado);
    }

    /**
     * Asigna un camión a un tramo validando capacidad contra el contenedor de la solicitud asociada.
     * Disponible para roles OPERADOR o ADMIN.
     */
    @PreAuthorize("hasAnyRole('OPERADOR','ADMIN')")
    @PutMapping("/{id}/asignar-camion")
    public ResponseEntity<TramoDto> asignarCamionATramo(
            @PathVariable Long id,
            @RequestBody AsignarCamionDto dto) {
        TramoDto tramoActualizado = gestorTrasladosService.asignarCamionATramo(id, dto.getId_camion());
        return ResponseEntity.ok(tramoActualizado);
    }

    /**
     * Marca el inicio de un tramo, actualizando su estado y fecha de inicio.
     * @param id El ID del tramo que se inicia.
     * @return El tramo actualizado al estado "En Progreso".
     */
    @PreAuthorize("hasRole('TRANSPORTISTA')")
    @PostMapping("/{id}/iniciar")
    public ResponseEntity<TramoDto> registrarInicio(@PathVariable Long id) {
        TramoDto tramoIniciado = gestorTrasladosService.iniciarTramo(id);
        return ResponseEntity.ok(tramoIniciado);
    }

    /**
     * Marca el fin de un tramo, actualizando su estado, fecha de fin y costos reales.
     * @param id El ID del tramo que finaliza.
     * @return El tramo actualizado al estado "Finalizado".
     */

    @PreAuthorize("hasRole('TRANSPORTISTA')")
    @PostMapping("/{id}/finalizar")
    public ResponseEntity<TramoDto> registrarFin(
            @PathVariable Long id) {
        TramoDto tramoFinalizado = gestorTrasladosService.finalizarTramo(id);
        return ResponseEntity.ok(tramoFinalizado);
    }

    /**
     * Lista los tramos del sistema, con capacidad de filtrar por camión asignado
     * o listar aquellos que no tienen ningún camión.
     * @param camionId (Opcional) El ID del camión para listar sus tramos.
     * @param asignado (Opcional) Si es 'false', lista solo tramos sin camión.
     * @return Una lista de tramos que cumplen con los criterios.
     */

    @PreAuthorize("hasAnyRole('ADMIN', 'TRANSPORTISTA')")
    @GetMapping
    public ResponseEntity<List<TramoDto>> listarTramos(
            @RequestParam Optional<Long> camionId,
            @RequestParam Optional<Boolean> asignado
    ) {
        List<TramoDto> tramos = gestorTrasladosService.listarTramos(camionId, asignado);
        return ResponseEntity.ok(tramos);
    }

}
