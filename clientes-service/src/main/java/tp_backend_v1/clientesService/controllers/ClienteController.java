package tp_backend_v1.clientesService.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tp_backend_v1.clientesService.dtos.ClienteDto;
import tp_backend_v1.clientesService.dtos.ContenedorDto;
import tp_backend_v1.clientesService.services.GestorClientesService;

import java.util.List;

@RestController
@RequestMapping("/clientes") // Define la URL base para todos los endpoints de este controlador
public class ClienteController {

    private final GestorClientesService gestorClientesService;

    @Autowired
    public ClienteController(GestorClientesService gestorClientesService) {
        this.gestorClientesService = gestorClientesService;
    }

    // Aquí dentro definiremos los métodos para cada operación (endpoint)
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ClienteDto> crearCliente(@RequestBody ClienteDto crearClienteDto) {
        ClienteDto nuevoCliente = gestorClientesService.crearCliente(crearClienteDto);
        return new ResponseEntity<>(nuevoCliente, HttpStatus.CREATED); // Devuelve 201 Created
    }

    @PreAuthorize("hasRole('CLIENTE,ADMIN')")
    @GetMapping("/buscar")
    public ResponseEntity<ClienteDto> buscarPorEmail(@RequestParam("email") String email) {
        // Si el servicio lanza ResourceNotFoundException, Spring automáticamente
        // devuelve un 404 al cliente (y a tu otro microservicio).
        ClienteDto cliente = gestorClientesService.buscarClientePorEmail(email);
        return ResponseEntity.ok(cliente);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<ClienteDto> obtenerClientePorId(@PathVariable Long id) {
        ClienteDto cliente = gestorClientesService.obtenerClientePorId(id);
        return ResponseEntity.ok(cliente); // Devuelve 200 OK
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<ClienteDto>> obtenerTodosLosClientes() {
        List<ClienteDto> clientes = gestorClientesService.obtenerTodosLosClientes();
        return ResponseEntity.ok(clientes);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<ClienteDto> actualizarCliente(@PathVariable Long id, @RequestBody ClienteDto clienteDto) {
        ClienteDto clienteActualizado = gestorClientesService.actualizarCliente(id, clienteDto);
        return ResponseEntity.ok(clienteActualizado);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> borrarCliente(@PathVariable Long id) {
        boolean borrar = gestorClientesService.borrarCliente(id);
        if (borrar) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

//    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMIN')")
//    @GetMapping("/{idCliente}/contenedores")
//    public ResponseEntity<List<ContenedorDto>> obtenerContenedoresDeCliente(@PathVariable Long idCliente) {
//        List<ContenedorDto> contenedores = gestorClientesService.listarContenedoresPorCliente(idCliente);
//        return ResponseEntity.ok(contenedores);
//    }
}
