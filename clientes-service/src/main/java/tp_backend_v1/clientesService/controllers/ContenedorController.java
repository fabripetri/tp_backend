package tp_backend_v1.clientesService.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tp_backend_v1.clientesService.dtos.*;
import tp_backend_v1.clientesService.services.GestorClientesService;

import java.util.List;

@RestController
@RequestMapping("/contenedores")
public class ContenedorController {

    private final GestorClientesService gestorClientesService;

    @Autowired
    public ContenedorController(GestorClientesService gestorClientesService) {
        this.gestorClientesService = gestorClientesService;
    }

    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMIN')")
    @PostMapping
    public ResponseEntity<ContenedorDto> registrarContenedor(@RequestBody CrearContenedorDto crearContenedorDto) {
        ContenedorDto nuevoContenedor = gestorClientesService.registrarContenedor(crearContenedorDto);
        return new ResponseEntity<>(nuevoContenedor, HttpStatus.CREATED);
    }

    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMIN', 'TRANSPORTISTA')")
    @GetMapping("/{id}")
    public ResponseEntity<ContenedorDto> obtenerContenedorPorId(@PathVariable Long id) {
        ContenedorDto contenedor = gestorClientesService.obtenerContenedorPorId(id);
        return ResponseEntity.ok(contenedor);
    }

    @PreAuthorize("hasAnyRole('OPERADOR', 'ADMIN')")
    @GetMapping
    public ResponseEntity<List<ContenedorDto>> listarTodosLosContenedores() {
        List<ContenedorDto> contenedores = gestorClientesService.obtenerTodosLosContenedores();
        return ResponseEntity.ok(contenedores);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{idContenedor}/asignar-cliente/{idCliente}")
    public ResponseEntity<ContenedorDto> asignarCliente(
            @PathVariable Long idContenedor,
            @PathVariable Long idCliente) {
        ContenedorDto contenedorActualizado = gestorClientesService.asignarClienteAContenedor(idContenedor, idCliente);
        return ResponseEntity.ok(contenedorActualizado);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{idContenedor}/desasignar-cliente")
    public ResponseEntity<ContenedorDto> desasignarCliente(@PathVariable Long idContenedor) {
        ContenedorDto contenedorActualizado = gestorClientesService.desasignarClienteDeContenedor(idContenedor);
        return ResponseEntity.ok(contenedorActualizado);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/estado")
    public ResponseEntity<CrearEstadoDto> crearEstadoContendor(
            @RequestBody CrearEstadoDto crearEstadoDto) {
        CrearEstadoDto estadoCreado = gestorClientesService.crearEstadoContenedor(crearEstadoDto);
        return new ResponseEntity<>(estadoCreado, HttpStatus.CREATED);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/estado")
    public ResponseEntity<List<CrearEstadoDto>> listarEstados() {
        List<CrearEstadoDto> estados = gestorClientesService.listarEstados();
        return ResponseEntity.ok(estados);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/estado/{id}")
    public ResponseEntity<Void> borrarEstado(@PathVariable Long id) {
        boolean borrado = gestorClientesService.borrarEstado(id);
        if (borrado) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
