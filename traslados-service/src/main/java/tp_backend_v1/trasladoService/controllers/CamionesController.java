package tp_backend_v1.trasladoService.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tp_backend_v1.trasladoService.dtos.AsignarDisponibilidadDto;
import tp_backend_v1.trasladoService.dtos.CamionDto;
import tp_backend_v1.trasladoService.services.GestorTrasladosService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/camiones")
public class CamionesController {

    private final GestorTrasladosService gestorTrasladosService;

    @Autowired
    public CamionesController(GestorTrasladosService gestorTrasladosService) {
        this.gestorTrasladosService = gestorTrasladosService;
    }

    // --- Aquí definiremos los endpoints ---
    /**
     * Registra un nuevo camión en el sistema.
     * @param crearCamionDto DTO con los datos para la creación del camión.
     * @return El camión creado con su ID asignado.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<CamionDto> registrarCamion(@RequestBody CamionDto crearCamionDto) {
        CamionDto nuevoCamion = gestorTrasladosService.registrarCamion(crearCamionDto);
        return new ResponseEntity<>(nuevoCamion, HttpStatus.CREATED);
    }

    /**
     * Lista todos los camiones, con filtros opcionales por disponibilidad y capacidad mínima.
     * @param disponible (Opcional) Filtra por camiones disponibles (true) o no disponibles (false).
     * @param capacidadMinKg (Opcional) Filtra por camiones con una capacidad en KG mayor o igual a la especificada.
     * @param capacidadMinVolumen (Opcional) Filtra por camiones con una capacidad en m3 mayor o igual a la especificada.
     * @return Una lista de camiones que cumplen con los criterios de búsqueda.
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'TRANSPORTISTA')")
    @GetMapping
    public ResponseEntity<List<CamionDto>> listarCamiones(
            @RequestParam Optional<Boolean> disponible,
            @RequestParam Optional<Double> capacidadMinKg,
            @RequestParam Optional<Double> capacidadMinVolumen
    ) {
        List<CamionDto> camiones = gestorTrasladosService.listarCamionesFiltrando(disponible, capacidadMinKg, capacidadMinVolumen);
        return ResponseEntity.ok(camiones);
    }

    /**
     * Obtiene los datos de un camión específico por su ID.
     * @param id El ID del camión a buscar.
     * @return Los datos del camión.
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'TRANSPORTISTA')")
    @GetMapping("/{id}")
    public ResponseEntity<CamionDto> obtenerCamionPorId(@PathVariable Long id) {
        CamionDto camion = gestorTrasladosService.obtenerCamionPorId(id);
        return ResponseEntity.ok(camion);
    }

    /**
     * Actualiza todos los datos de un camión existente.
     * @param id El ID del camión a actualizar.
     * @param camionDto DTO con la información completa y actualizada del camión.
     * @return El camión con sus datos actualizados.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<CamionDto> actualizarCamion(@PathVariable Long id, @RequestBody CamionDto camionDto) {
        CamionDto camionActualizado = gestorTrasladosService.actualizarCamion(id, camionDto);
        return ResponseEntity.ok(camionActualizado);
    }

    /**
     * Actualiza únicamente la disponibilidad de un camión específico.
     * @param id El ID del camión a actualizar.
     * @param asignarDisponibilidadDto que contiene el nuevo estado de disponibilidad.
     * @return El camión con su disponibilidad actualizada.
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'TRANSPORTISTA')")
    @PatchMapping("/{id}/disponibilidad")
    public ResponseEntity<CamionDto> actualizarDisponibilidad(
            @PathVariable Long id,
            @RequestBody AsignarDisponibilidadDto asignarDisponibilidadDto
    ) {
        CamionDto camionActualizado =
                gestorTrasladosService.asignarDisponibilidad(id, asignarDisponibilidadDto.getDisponibilidad());
        return ResponseEntity.ok(camionActualizado);
    }

}