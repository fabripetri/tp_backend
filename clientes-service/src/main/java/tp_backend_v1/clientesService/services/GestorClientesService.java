package tp_backend_v1.clientesService.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tp_backend_v1.clientesService.dtos.*;
import tp_backend_v1.clientesService.models.Cliente;
import tp_backend_v1.clientesService.models.Contenedor;
import tp_backend_v1.clientesService.models.EstadoContenedor;
import tp_backend_v1.clientesService.exceptions.ResourceAlreadyExistsException;
import tp_backend_v1.clientesService.exceptions.ResourceNotFoundException;
import tp_backend_v1.clientesService.repositories.ClienteRepository;
import tp_backend_v1.clientesService.repositories.ContenedorRepository;
import tp_backend_v1.clientesService.repositories.EstadoContenedorRepository;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GestorClientesService {
    // Logger para registrar información, advertencias y errores.
    private static final Logger logger = LoggerFactory.getLogger(GestorClientesService.class);

    private final ClienteRepository clienteRepository;
    private final ContenedorRepository contenedorRepository;
    private final EstadoContenedorRepository estadoContenedorRepository;

    @Autowired
    public GestorClientesService(ClienteRepository clientesRepository,
                                 ContenedorRepository contenedorRepository,
                                 EstadoContenedorRepository estadoContenedorRepository
    ) {
        this.clienteRepository = clientesRepository;
        this.contenedorRepository = contenedorRepository;
        this.estadoContenedorRepository = estadoContenedorRepository;
    }
    
    //Mapear Cliente a ClienteDto
    public ClienteDto mapearCliente(Cliente cliente){
        ClienteDto clienteDto = new ClienteDto();
        clienteDto.setId_cliente(cliente.getId_cliente());
        clienteDto.setNombre(cliente.getNombre());
        clienteDto.setApellido(cliente.getApellido());
        clienteDto.setTelefono(cliente.getTelefono());
        clienteDto.setEmail(cliente.getEmail());
        return clienteDto;
    }

    public ContenedorDto mapearContenedor(Contenedor contenedor){
        ContenedorDto contenedorDto = new ContenedorDto();
        contenedorDto.setId_contenedor(contenedor.getId_contenedor());
        contenedorDto.setPeso_kg(contenedor.getPeso_kg());
        contenedorDto.setVolumen_m3(contenedor.getVolumen_m3());
        if (contenedor.getCliente() != null) {
            contenedorDto.setId_cliente(contenedor.getCliente().getId_cliente());
        } else {
            contenedorDto.setId_cliente(null);
        }
        contenedorDto.setId_estado(contenedor.getEstado().getId_estado_contenedor());
        return contenedorDto;
    }

    private CrearEstadoDto mapearEstadoContenedor(EstadoContenedor estado) {
        CrearEstadoDto dto = new CrearEstadoDto();
        dto.setId_estado_contenedor(estado.getId_estado_contenedor());
        dto.setEstado(estado.getEstado());
        dto.setDescripcion(estado.getDescripcion());
        return dto;
    }

    public ClienteDto crearCliente(ClienteDto crearClienteDto) {
        Cliente cliente = new Cliente();
        cliente.setNombre(crearClienteDto.getNombre());
        cliente.setApellido(crearClienteDto.getApellido());
        cliente.setTelefono(crearClienteDto.getTelefono());
        cliente.setEmail(crearClienteDto.getEmail());
        cliente = clienteRepository.save(cliente);
        return mapearCliente(cliente);
    }

    public ClienteDto obtenerClientePorId(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente con ID " + id + " no encontrado."));
        return mapearCliente(cliente);
    }

    public List<ClienteDto> obtenerTodosLosClientes() {
        List<Cliente> clientes = clienteRepository.findAll();
        logger.info("Se recuperaron {} clientes de la base de datos.", clientes.size());
        return clientes.stream().map(this::mapearCliente).collect(Collectors.toList());
    }

    public ClienteDto actualizarCliente(Long id, ClienteDto clienteDto) {
        Cliente clienteActualizacion = clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente con ID " + id + " no encontrado."));

        if (clienteDto.getNombre() != null) {
            clienteActualizacion.setNombre(clienteDto.getNombre());
        }
        if (clienteDto.getApellido() != null) {
            clienteActualizacion.setApellido(clienteDto.getApellido());
        }
        if (clienteDto.getTelefono() != null) {
            clienteActualizacion.setTelefono(clienteDto.getTelefono());
        }
        if (clienteDto.getEmail() != null) {
            clienteActualizacion.setEmail(clienteDto.getEmail());
        }
        Cliente clienteGuardado = clienteRepository.save(clienteActualizacion);
        logger.info("Cliente con ID {} actualizado correctamente.", id);
        return mapearCliente(clienteGuardado);
    }

    public boolean borrarCliente(Long id) {
        if (clienteRepository.existsById(id)){
            clienteRepository.deleteById(id);
            return true;
        }
        throw new ResourceNotFoundException("No se puede borrar. Cliente con ID " + id + " no encontrado.");
    }

    public ContenedorDto registrarContenedor(CrearContenedorDto dto) {

        // 1. Gestionar Estado (Igual que antes)
        Long idEstado = dto.getId_estado() != null ? dto.getId_estado() : 1L;
        EstadoContenedor estado = estadoContenedorRepository.findById(idEstado)
                .orElseThrow(() -> new ResourceNotFoundException("Estado no encontrado"));

        Contenedor contenedor = new Contenedor();
        contenedor.setEstado(estado);

        // 2. GESTIONAR CLIENTE (Lógica Flexible)
        if (dto.getId_cliente() != null) {
            // CASO A: Viene un ID, buscamos y asignamos el cliente
            Cliente cliente = clienteRepository.findById(dto.getId_cliente())
                    .orElseThrow(() -> new ResourceNotFoundException("Cliente con ID " + dto.getId_cliente() + " no encontrado."));
            contenedor.setCliente(cliente);
        } else {
            // CASO B: No viene ID, dejamos el cliente en NULL (permitido ahora)
            // Esto es útil para stock propio o contenedores sin asignar
            contenedor.setCliente(null);
        }

        // 3. Resto de datos
        Double peso = dto.getPeso_kg() != null ? dto.getPeso_kg() : 0.0;
        Double volumen = dto.getVolumen_m3() != null ? dto.getVolumen_m3() : 0.0;
        contenedor.setPeso_kg(peso);
        contenedor.setVolumen_m3(volumen);

        // 4. Guardar
        Contenedor contenedorGuardado = contenedorRepository.save(contenedor);

        // Log dinámico
        if (contenedorGuardado.getCliente() != null) {
            logger.info("Contenedor ID {} registrado para cliente {}.", contenedorGuardado.getId_contenedor(), contenedorGuardado.getCliente().getId_cliente());
        } else {
            logger.info("Contenedor ID {} registrado SIN cliente asignado.", contenedorGuardado.getId_contenedor());
        }

        return mapearContenedor(contenedorGuardado);
    }

    public ContenedorDto asignarClienteAContenedor(Long idContenedor, Long idCliente) {
        Contenedor contenedor = contenedorRepository.findById(idContenedor)
                .orElseThrow(() -> new ResourceNotFoundException("Contenedor con ID " + idContenedor + " no encontrado."));

        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente con ID " + idCliente + " no encontrado."));

        if (contenedor.getCliente() != null) {
            throw new ResourceAlreadyExistsException("El contenedor con ID " + idContenedor + " ya está asignado al cliente con ID " + contenedor.getCliente().getId_cliente());
        }

        EstadoContenedor estadoAsignado = estadoContenedorRepository.findByEstado("Asignado")
                .orElseThrow(() -> new ResourceNotFoundException("El estado 'Asignado' no se encuentra configurado en el sistema."));

        contenedor.setCliente(cliente);
        contenedor.setEstado(estadoAsignado);
        Contenedor contenedorGuardado = contenedorRepository.save(contenedor);
        logger.info("Contenedor con ID {} asignado al cliente con ID {}.", idContenedor, idCliente);

        return mapearContenedor(contenedorGuardado);
    }

    public ContenedorDto desasignarClienteDeContenedor(Long idContenedor) {
        Contenedor contenedor = contenedorRepository.findById(idContenedor)
                .orElseThrow(() -> new ResourceNotFoundException("Contenedor con ID "
                        + idContenedor + " no encontrado."));

        if (contenedor.getCliente() == null) {
            throw new ResourceNotFoundException("El contenedor con ID "
                    + idContenedor + " no tiene un cliente asignado.");
        }

        EstadoContenedor estadoSinAsignar = estadoContenedorRepository.findByEstado("Sin asignar")
                .orElseThrow(() ->
                        new ResourceNotFoundException("El estado" +
                                " 'Sin asignar' no se encuentra configurado en el sistema."));

        contenedor.setCliente(null);
        contenedor.setEstado(estadoSinAsignar);
        Contenedor contenedorGuardado = contenedorRepository.save(contenedor);
        logger.info("El cliente del contenedor con ID {} ha sido desasignado.", idContenedor);

        return mapearContenedor(contenedorGuardado);
    }

    public CrearEstadoDto crearEstadoContenedor(CrearEstadoDto crearEstadoDto) {
        estadoContenedorRepository.findByEstadoIgnoreCase(crearEstadoDto.getEstado())
                .ifPresent(e -> {
                    throw new ResourceAlreadyExistsException("Ya existe un estado con el nombre: "
                            + crearEstadoDto.getEstado());
                });

        EstadoContenedor nuevoEstado = new EstadoContenedor();
        nuevoEstado.setEstado(crearEstadoDto.getEstado());
        nuevoEstado.setDescripcion(crearEstadoDto.getDescripcion());

        EstadoContenedor estadoGuardado = estadoContenedorRepository.save(nuevoEstado);
        logger.info("Nuevo estado de contenedor creado: '{}' con ID {}",
                estadoGuardado.getEstado(), estadoGuardado.getId_estado_contenedor());

        return mapearEstadoContenedor(estadoGuardado);
    }

    public boolean borrarEstado(Long id) {
        if (estadoContenedorRepository.existsById(id)){
            estadoContenedorRepository.deleteById(id);
            return true;
        }
        throw new ResourceNotFoundException("No se puede borrar. Estado con ID " + id + " no encontrado.");
    }


    public List<CrearEstadoDto> listarEstados() {
        List<EstadoContenedor> estados = estadoContenedorRepository.findAll();
        logger.info("Se recuperaron {} estados de la base de datos.", estados.size());
        return estados.stream()
                .map(this::mapearEstadoContenedor)
                .collect(Collectors.toList());
                }

    public List<ContenedorDto> obtenerTodosLosContenedores() {
        List<Contenedor> contenedores = contenedorRepository.findAll();
        logger.info("Se recuperaron {} contenedores de la base de datos.", contenedores.size());
        return contenedores.stream().map(this::mapearContenedor).collect(Collectors.toList());
    }

    public ClienteDto buscarClientePorEmail(String email) {
        return clienteRepository.findByEmail(email)
                .map(cliente -> {
                    logger.info("Se encontró el cliente {} con email {}", cliente.getNombre(), cliente.getEmail());
                    return mapearCliente(cliente);
                })
                .orElseThrow(() -> new ResourceNotFoundException("No se ha encontrado un" +
                        " cliente con el email: " + email));
    }

    public ContenedorDto obtenerContenedorPorId(Long id) {
        Contenedor contenedor = contenedorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contenedor con ID " + id + " no encontrado."));
        return mapearContenedor(contenedor);
    }
}
