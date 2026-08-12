package tp_backend_v1.solicitudesService.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tp_backend_v1.solicitudesService.dtos.*; // Importa tus DTOs de Tarifa
import tp_backend_v1.solicitudesService.services.GestorSolicitudesService;

@RestController
@RequestMapping("/tarifas")
public class TarifasController {

    private final GestorSolicitudesService gestorSolicitudesService;

    @Autowired
    public TarifasController(GestorSolicitudesService gestorSolicitudesService) {
        this.gestorSolicitudesService = gestorSolicitudesService;
    }

    // --- Aquí definiremos los endpoints ---
    /**
     * Crea una nueva instancia de tarifa para una solicitud específica.
     * 
     * @param crearTarifaDto DTO con el ID de la solicitud y el importe final.
     * @return La tarifa creada con su ID.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<TarifaDto> crearTarifa(@RequestBody CrearTarifaDto crearTarifaDto) {
        TarifaDto nuevaTarifa = gestorSolicitudesService.crearTarifa(crearTarifaDto);
        return new ResponseEntity<>(nuevaTarifa, HttpStatus.CREATED);
    }

    /**
     * Obtiene la tarifa asociada a una solicitud específica.
     * 
     * @param id El ID de la tarifa.
     * @return Los datos de la tarifa correspondiente.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<TarifaDto> obtenerTarifaPorId(@PathVariable Long id) {
        TarifaDto tarifa = gestorSolicitudesService.obtenerTarifaPorId(id);
        return ResponseEntity.ok(tarifa);
    }

    /**
     * Actualiza el importe de una instancia de tarifa ya existente.
     * 
     * @param id        El ID de la tarifa a actualizar.
     * @param tarifaDto DTO con la nueva información.
     * @return La tarifa con los datos actualizados.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<TarifaDto> actualizarTarifa(@PathVariable Long id, @RequestBody TarifaDto tarifaDto) {
        TarifaDto tarifaActualizada = gestorSolicitudesService.actualizarTarifa(id, tarifaDto);
        return ResponseEntity.ok(tarifaActualizada);
    }

    @GetMapping("/solicitud/{idSolicitud}") // Ruta correcta: base "/tarifas" + "/solicitud/{idSolicitud}"
    public ResponseEntity<TarifaDto> obtenerTarifaDeSolicitud(@PathVariable Long idSolicitud) {
        TarifaDto tarifa = gestorSolicitudesService.obtenerTarifaPorSolicitud(idSolicitud);
        return ResponseEntity.ok(tarifa);
    }

}
