package tp_backend_v1.trasladoService.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tp_backend_v1.trasladoService.dtos.ContenedorDto; // Asumiendo que existe un DTO para Contenedor
import tp_backend_v1.trasladoService.dtos.DepositoDto;
import tp_backend_v1.trasladoService.services.GestorTrasladosService;

import java.util.List;

@RestController
@RequestMapping("/depositos")
public class DepositosController {

    private final GestorTrasladosService gestorTrasladosService;

    @Autowired
    public DepositosController(GestorTrasladosService gestorTrasladosService) {
        this.gestorTrasladosService = gestorTrasladosService;
    }

    // --- Aquí definiremos los endpoints ---
    /**
     * Registra un nuevo depósito en el sistema.
     * @param crearDepositoDto DTO con los datos para la creación del depósito.
     * @return El depósito creado con su ID asignado.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<DepositoDto> registrarDeposito(@RequestBody DepositoDto crearDepositoDto) {
        DepositoDto nuevoDeposito = gestorTrasladosService.registrarDeposito(crearDepositoDto);
        return new ResponseEntity<>(nuevoDeposito, HttpStatus.CREATED);
    }

    /**
     * Lista todos los depósitos registrados en el sistema.
     * @return Una lista de todos los depósitos.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<DepositoDto>> listarTodosLosDepositos() {
        List<DepositoDto> depositos = gestorTrasladosService.listarDepositos();
        return ResponseEntity.ok(depositos);
    }

    /**
     * Obtiene los datos de un depósito específico por su ID.
     * @param id El ID del depósito a buscar.
     * @return Los datos del depósito.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<DepositoDto> obtenerDepositoPorId(@PathVariable Long id) {
        DepositoDto deposito = gestorTrasladosService.obtenerDepositoPorId(id);
        return ResponseEntity.ok(deposito);
    }

    /**
     * Actualiza la información de un depósito existente.
     * @param id El ID del depósito a actualizar.
     * @param depositoDto DTO con la información actualizada del depósito.
     * @return El depósito con sus datos actualizados.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<DepositoDto> actualizarDeposito(@PathVariable Long id, @RequestBody DepositoDto depositoDto) {
        DepositoDto depositoActualizado = gestorTrasladosService.actualizarDeposito(id, depositoDto);
        return ResponseEntity.ok(depositoActualizado);
    }

    /**
     * Lista todos los contenedores que se encuentran actualmente en un depósito específico.
     * @param id El ID del depósito.
     * @return Una lista de los contenedores presentes en el depósito.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}/contenedores")
    public ResponseEntity<List<ContenedorDto>> listarContenedoresEnDeposito(@PathVariable Long id) {
        List<ContenedorDto> contenedores = gestorTrasladosService.listarContenedoresActuales(id);
        return ResponseEntity.ok(contenedores);
    }









}