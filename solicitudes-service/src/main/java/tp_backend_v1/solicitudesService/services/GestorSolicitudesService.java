package tp_backend_v1.solicitudesService.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import tp_backend_v1.solicitudesService.exceptions.ResourceNotFoundException;
import tp_backend_v1.solicitudesService.dtos.*;
import tp_backend_v1.solicitudesService.models.EstadoSolicitud;
import tp_backend_v1.solicitudesService.models.HistorialEstadoSolicitud;
import tp_backend_v1.solicitudesService.models.Solicitud;
import tp_backend_v1.solicitudesService.models.Tarifa;
import tp_backend_v1.solicitudesService.repositories.EstadoSolicitudRepository;
import tp_backend_v1.solicitudesService.repositories.HistorialEstadoSolicitudRepository;
import tp_backend_v1.solicitudesService.repositories.SolicitudRepository;
import tp_backend_v1.solicitudesService.repositories.TarifaRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;


@Service
public class GestorSolicitudesService {

    private final EstadoSolicitudRepository estadoSolicitudRepository;
    private final HistorialEstadoSolicitudRepository historialEstadoSolicitudRepository;
    private final SolicitudRepository solicitudRepository;
    private final TarifaRepository tarifaRepository;

    private final WebClient webClient;

    @Value("${app.clientes-service.url}")
    private String clientesServiceUrl;

    @Value("${app.traslados-service.url}")
    private String trasladosServiceUrl;

    @Autowired
    public GestorSolicitudesService(EstadoSolicitudRepository estadoSolicitudRepository,
                                    HistorialEstadoSolicitudRepository historialEstadoSolicitudRepository,
                                    SolicitudRepository solicitudRepository,
                                    TarifaRepository tarifaRepository,
                                    WebClient.Builder webClientBuilder) {
        this.estadoSolicitudRepository = estadoSolicitudRepository;
        this.historialEstadoSolicitudRepository = historialEstadoSolicitudRepository;
        this.solicitudRepository = solicitudRepository;
        this.tarifaRepository = tarifaRepository;
        this.webClient = webClientBuilder.build();
    }

    @Transactional
    public SolicitudDto crearSolicitud(CrearSolicitudDto dto) {
        // 1. Gestionar Cliente (Busca por email o crea nuevo)
        Long idCliente = gestionarCliente(dto.getDatosCliente());

        // 2. GESTIONAR CONTENEDOR (CORREGIDO)
        // Verificamos si en el DTO viene un ID de contenedor para reutilizarlo
        Long idContenedor;
        if (dto.getDatosContenedor().getId_contenedor() != null) {
            // CASO A: Reutilizar existente (El usuario envió el ID)
            idContenedor = dto.getDatosContenedor().getId_contenedor();
        } else {
            // CASO B: Crear nuevo (No enviaron ID, se crea uno asociado al cliente)
            idContenedor = crearContenedor(dto.getDatosContenedor(), idCliente);
        }

        // 3. Obtener Tarifa
        Optional<Tarifa> tarifa;
        try {
            tarifa = tarifaRepository.findById(dto.getFk_tarifa());
        } catch (Exception e) {
            throw new ResourceNotFoundException("Tarifa con ID "
                    + dto.getFk_tarifa() + " no encontrada.");
        }

        // 4. Crear la Solicitud
        Solicitud solicitud = new Solicitud();
        solicitud.setFk_cliente(idCliente);
        solicitud.setFk_contenedor(idContenedor);
        solicitud.setLatitudOrigen(dto.getLatitudOrigen());
        solicitud.setLongitudOrigen(dto.getLongitudOrigen());
        solicitud.setLatitudDestino(dto.getLatitudDestino());
        solicitud.setLongitudDestino(dto.getLongitudDestino());
        solicitud.setFk_tarifa(dto.getFk_tarifa());

        // Inicializar costos y tiempos en 0.0 para cumplir con la BD (Not Null)
        solicitud.setCosto_estimado(0.0);
        solicitud.setCosto_final(0.0);
        solicitud.setTiempo_estimado(0.0);
        solicitud.setTiempo_real(0.0);

        solicitud = solicitudRepository.save(solicitud);

        // 5. Preparar datos para notificar a Traslados
        SolicitudYTarifaDto solicitudYTarifaDto = new SolicitudYTarifaDto();
        solicitudYTarifaDto.setSolicitudDto(mapearSolicitudASolicitudDto(solicitud));

        // Validamos que la tarifa exista antes de usar .get()
        if(tarifa.isPresent()) {
            solicitudYTarifaDto.setTarifaDto(mapearTarifaADto(tarifa.get()));
        } else {
            throw new ResourceNotFoundException("Tarifa no encontrada para asociar a la notificación.");
        }

        // 6. Gestionar Historial (Estado Inicial)
        EstadoSolicitud estadoInicial = estadoSolicitudRepository.findByNombre("Borrador")
                .orElseThrow(() -> new RuntimeException("Estado inicial 'Borrador' no configurado."));

        HistorialEstadoSolicitud historial = new HistorialEstadoSolicitud();
        historial.setSolicitud(solicitud);
        historial.setEstadoSolicitud(estadoInicial);
        historial.setFecha_inicio(LocalDateTime.now());
        historial.setDescripcion("Solicitud iniciada automáticamente.");
        historial.setNombre(estadoInicial.getNombre());

        historialEstadoSolicitudRepository.save(historial);

        // 7. Notificar al microservicio de traslados (Cálculo de rutas)
        notificarTraslados(solicitudYTarifaDto);

        return mapearSolicitudASolicitudDto(solicitud);
    }

    private Long gestionarCliente(ClienteDto clienteDto) {
        if (clienteDto.getEmail() == null || clienteDto.getEmail().isBlank()) {
            throw new RuntimeException("El email es obligatorio para identificar al cliente.");
        }
        try {
            ClienteDto clienteExistente = webClient.get()
                    .uri(clientesServiceUrl + "/clientes/buscar?email=" + clienteDto.getEmail())
                    .retrieve()
                    .bodyToMono(ClienteDto.class)
                    .block();
            if (clienteExistente != null) {
                return clienteExistente.getId_cliente();
            }
        } catch (WebClientResponseException.NotFound e) {
            // Continúa para crearlo
        } catch (Exception e) {
            System.err.println("Advertencia al buscar cliente: " + e.getMessage());
        }
        ClienteDto nuevoCliente = webClient.post()
                .uri(clientesServiceUrl + "/clientes")
                .bodyValue(clienteDto)
                .retrieve()
                .bodyToMono(ClienteDto.class)
                .block();
        return nuevoCliente.getId_cliente();
    }

    private Long crearContenedor(ContenedorDto contenedorDto, Long idCliente) {
        contenedorDto.setId_cliente(idCliente);
        ContenedorDto nuevo = webClient.post()
                .uri(clientesServiceUrl + "/contenedores")
                .bodyValue(contenedorDto)
                .retrieve()
                .bodyToMono(ContenedorDto.class)
                .block();
        return nuevo.getId_contenedor();
    }

    private void notificarTraslados(SolicitudYTarifaDto solicitudYTarifaDto) {
        try {
            webClient.post()
                    .uri(trasladosServiceUrl + "/rutas/calcular-tentativas")
                    .bodyValue(solicitudYTarifaDto)
                    .retrieve()
                    .toBodilessEntity()
                    .subscribe(
                            ok -> { /* notificación exitosa, sin acción */ },
                            error -> {
                                // Evitar onErrorDropped: registrar y continuar sin afectar la creación
                                System.err.println("No se pudo notificar a traslados (se continuará de todas formas): " + error.getMessage());
                            }
                    );
        } catch (Exception e) {
            System.err.println("No se pudo notificar a traslados: " + e.getMessage());
        }
    }

    public SolicitudDto obtenerSolicitudPorContenedor(Long contenedorId) {
        Solicitud solicitud = solicitudRepository.buscarPorIdContenedor(contenedorId)
                .orElseThrow(() -> new RuntimeException("No existe ninguna solicitud activa asociada al contenedor ID:" +
                        " " + contenedorId));

        return mapearSolicitudASolicitudDto(solicitud);
    }
    
    public EstadoSolicitudDto consultarEstadoActual(Long id) {
        Solicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Solicitud con ID " + id + " no encontrada."));

        HistorialEstadoSolicitud ultimo = historialEstadoSolicitudRepository
                .findUltimoPorSolicitud(solicitud.getId_solicitud());

        if (ultimo == null) {
            throw new RuntimeException("La solicitud no posee historial de estados.");
        }

        return mapearEstadoSolicitudADto(ultimo.getEstadoSolicitud());
    }

    public SolicitudDto actualizarCostosYTiempos(Long id, ActualizarFinalizacionDto finalizacionDto) {
        Solicitud solicitud = solicitudRepository.findById(id).orElseThrow(() ->
                new RuntimeException("Solicitud con ID " + id + " no encontrada."));

        if (finalizacionDto.getTiempo_real() != null) {
            solicitud.setTiempo_real(finalizacionDto.getTiempo_real());
        }
        if (finalizacionDto.getCosto_final() != null) {
            solicitud.setCosto_final(finalizacionDto.getCosto_final());
        }

        solicitudRepository.save(solicitud);
        return mapearSolicitudASolicitudDto(solicitud);
    }

    public List<HistorialEstadoSolicitudDto> obtenerHistorialDeEstados(Long id) {
        if (!solicitudRepository.existsById(id)) {
            return new ArrayList<>();
        }
        List<HistorialEstadoSolicitud> historial = historialEstadoSolicitudRepository.findBySolicitudId(id);

        return historial.stream()
                .map(this::mapearHistorialDto)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private HistorialEstadoSolicitudDto mapearHistorialDto(HistorialEstadoSolicitud historial) {
        HistorialEstadoSolicitudDto dto = new HistorialEstadoSolicitudDto();
        dto.setId_solicitud(historial.getSolicitud().getId_solicitud());
        dto.setNombre_estado(historial.getEstadoSolicitud().getNombre());
        if (historial.getFecha_inicio() != null) {
            dto.setFecha_inicio(historial.getFecha_inicio().toString());
        }
        if (historial.getFecha_fin() != null) {
            dto.setFecha_fin(historial.getFecha_fin().toString());
        }
        dto.setDescripcion(historial.getDescripcion());
        return dto;
    }

    @Transactional
    public SolicitudDto programarSolicitud(Long id, ProgramarSolicitudDto programarSolicitudDto) {
        Solicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Solicitud con ID " + id + " no encontrada."));

        // Actualizar estimados si vienen provistos
        if (programarSolicitudDto.getCosto_estimado() != null) {
            solicitud.setCosto_estimado(programarSolicitudDto.getCosto_estimado());
        }
        if (programarSolicitudDto.getTiempo_estimado() != null) {
            solicitud.setTiempo_estimado(programarSolicitudDto.getTiempo_estimado());
        }
        solicitudRepository.save(solicitud);

        // Cerrar último estado y abrir "Programada"
        HistorialEstadoSolicitud ultimo = historialEstadoSolicitudRepository.findUltimoPorSolicitud(id);
        if (ultimo != null && ultimo.getFecha_fin() == null) {
            ultimo.setFecha_fin(LocalDateTime.now());
            historialEstadoSolicitudRepository.save(ultimo);
        }

        EstadoSolicitud estadoProgramada = estadoSolicitudRepository.findByNombre("Programada")
                .orElseThrow(() -> new RuntimeException("Estado 'Programada' no configurado."));

        HistorialEstadoSolicitud nuevoHistorial = new HistorialEstadoSolicitud();
        nuevoHistorial.setSolicitud(solicitud);
        nuevoHistorial.setEstadoSolicitud(estadoProgramada);
        nuevoHistorial.setFecha_inicio(LocalDateTime.now());
        nuevoHistorial.setDescripcion("Solicitud programada tras asignar ruta definitiva.");
        nuevoHistorial.setNombre(estadoProgramada.getNombre());
        historialEstadoSolicitudRepository.save(nuevoHistorial);

        return mapearSolicitudASolicitudDto(solicitud);
    }

    @Transactional
    public void marcarEnTransito(Long id) {
        Solicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Solicitud con ID " + id + " no encontrada."));

        // Cerrar último estado si está abierto
        HistorialEstadoSolicitud ultimo = historialEstadoSolicitudRepository.findUltimoPorSolicitud(id);
        if (ultimo != null && ultimo.getFecha_fin() == null) {
            // Idempotencia: si ya está en "En Transito", no crear otra entrada
            if (ultimo.getEstadoSolicitud() != null
                    && "En Transito".equalsIgnoreCase(ultimo.getEstadoSolicitud().getNombre())) {
                return; // ya está en tránsito
            }
            ultimo.setFecha_fin(LocalDateTime.now());
            historialEstadoSolicitudRepository.save(ultimo);
        }

        EstadoSolicitud enTransito = estadoSolicitudRepository.findByNombre("En Transito")
                .orElseThrow(() -> new RuntimeException("Estado 'En Transito' no configurado."));

        HistorialEstadoSolicitud nuevo = new HistorialEstadoSolicitud();
        nuevo.setSolicitud(solicitud);
        nuevo.setEstadoSolicitud(enTransito);
        nuevo.setFecha_inicio(LocalDateTime.now());
        nuevo.setDescripcion("Solicitud en tránsito al iniciar un tramo.");
        nuevo.setNombre(enTransito.getNombre());
        historialEstadoSolicitudRepository.save(nuevo);
    }

    private SolicitudDto mapearSolicitudASolicitudDto(Solicitud solicitud) {
        SolicitudDto dto = new SolicitudDto();
        dto.setId_solicitud(solicitud.getId_solicitud());
        dto.setFk_cliente(solicitud.getFk_cliente());
        dto.setFk_contenedor(solicitud.getFk_contenedor());
        dto.setCosto_estimado(solicitud.getCosto_estimado());
        dto.setCosto_final(solicitud.getCosto_final());
        dto.setTiempo_estimado(solicitud.getTiempo_estimado());
        dto.setTiempo_real(solicitud.getTiempo_real());

        // --- CORRECCIÓN CRÍTICA ---
        // Convertimos explícitamente a String para evitar que viajen nulos o tipos incorrectos
        // y prevenir el error de "parsearCoordenadaOBadRequest" en Traslados.
        if (solicitud.getLatitudOrigen() != null)
            dto.setLatitudOrigen(String.valueOf(solicitud.getLatitudOrigen()));
        if (solicitud.getLongitudOrigen() != null)
            dto.setLongitudOrigen(String.valueOf(solicitud.getLongitudOrigen()));
        if (solicitud.getLatitudDestino() != null)
            dto.setLatitudDestino(String.valueOf(solicitud.getLatitudDestino()));
        if (solicitud.getLongitudDestino() != null)
            dto.setLongitudDestino(String.valueOf(solicitud.getLongitudDestino()));

        return dto;
    }

    @Transactional
    public HistorialEstadoSolicitudDto agregarEstadoAHistorial(Long idSolicitud, CrearHistorialDto crearHistorialDto) {
        Solicitud solicitud = solicitudRepository.findById(idSolicitud)
                .orElseThrow(() -> new RuntimeException("Solicitud con ID " + idSolicitud + " no encontrada."));

        EstadoSolicitud estado = estadoSolicitudRepository.findById(crearHistorialDto.getId_estado())
                .orElseThrow(() -> new RuntimeException("Estado con ID " + crearHistorialDto.getId_estado() + " no encontrado."));

        HistorialEstadoSolicitud ultimo = historialEstadoSolicitudRepository
                .findUltimoPorSolicitud(idSolicitud);
        if (ultimo != null && ultimo.getFecha_fin() == null) {
            ultimo.setFecha_fin(LocalDateTime.now());
            historialEstadoSolicitudRepository.save(ultimo);
        }

        HistorialEstadoSolicitud nuevoHistorial = new HistorialEstadoSolicitud();
        nuevoHistorial.setSolicitud(solicitud);
        nuevoHistorial.setEstadoSolicitud(estado);
        nuevoHistorial.setFecha_inicio(LocalDateTime.now());
        nuevoHistorial.setDescripcion(crearHistorialDto.getObservaciones());
        nuevoHistorial.setNombre(estado.getNombre());

        HistorialEstadoSolicitud historialGuardado = historialEstadoSolicitudRepository.save(nuevoHistorial);

        return mapearHistorialDto(historialGuardado);
    }

    public List<SolicitudDto> listarSolicitudesConFiltros(Long clienteId, Long estadoId, String fechaDesde, String fechaHasta) {
        LocalDateTime desde = null;
        LocalDateTime hasta = null;
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        if (fechaDesde != null && !fechaDesde.isBlank()) {
            LocalDate d = LocalDate.parse(fechaDesde, fmt);
            desde = d.atStartOfDay();
        }
        if (fechaHasta != null && !fechaHasta.isBlank()) {
            LocalDate h = LocalDate.parse(fechaHasta, fmt);
            hasta = h.atTime(23, 59, 59);
        }

        final LocalDateTime fDesde = desde;
        final LocalDateTime fHasta = hasta;
        final Long fEstadoId = estadoId;
        final Long fClienteId = clienteId;

        List<Solicitud> base = solicitudRepository.findAll();

        List<Solicitud> filtradas = base.stream()
                .filter(s -> {
                    if (fClienteId == null) return true;
                    return fClienteId.equals(s.getFk_cliente());
                })
                .filter(s -> {
                    if (fEstadoId == null) return true;
                    HistorialEstadoSolicitud ultimo = historialEstadoSolicitudRepository.findUltimoPorSolicitud(s.getId_solicitud());
                    return ultimo != null && ultimo.getEstadoSolicitud() != null && fEstadoId.equals(ultimo.getEstadoSolicitud().getId_estado_solicitud());
                })
                .filter(s -> {
                    if (fDesde == null && fHasta == null) return true;
                    List<HistorialEstadoSolicitud> historial = historialEstadoSolicitudRepository.findBySolicitudId(s.getId_solicitud());
                    if (historial == null || historial.isEmpty()) return false;
                    LocalDateTime fechaCreacion = historial.get(0).getFecha_inicio();
                    if (fechaCreacion == null) return false;
                    boolean okDesde = (fDesde == null) || !fechaCreacion.isBefore(fDesde);
                    boolean okHasta = (fHasta == null) || !fechaCreacion.isAfter(fHasta);
                    return okDesde && okHasta;
                })
                .toList();

        return filtradas.stream()
                .map(this::mapearSolicitudASolicitudDto)
                .collect(Collectors.toList());
    }

    public TarifaDto obtenerTarifaPorId(Long id) {
        Tarifa tarifa = tarifaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tarifa con ID " + id + " no encontrada."));
        return mapearTarifaADto(tarifa);
    }

    public TarifaDto crearTarifa(CrearTarifaDto crearTarifaDto) {
        Tarifa tarifa = new Tarifa();
        tarifa.setValor_km(crearTarifaDto.getValor_km());
        tarifa.setValor_lts_combustible(crearTarifaDto.getValor_lts_combustible());
        Tarifa guardada = tarifaRepository.save(tarifa);
        return mapearTarifaADto(guardada);
    }

    public TarifaDto actualizarTarifa(Long id, TarifaDto tarifaDto) {
        Tarifa tarifa = tarifaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tarifa con ID " + id + " no encontrada."));
        tarifa.setValor_km(tarifaDto.getValor_km());
        tarifa.setValor_lts_combustible(tarifaDto.getValor_lts_combustible());
        Tarifa guardada = tarifaRepository.save(tarifa);
        return mapearTarifaADto(guardada);
    }

    public EstadoSolicitudDto crearEstadoSolicitud(EstadoSolicitudDto estadoDto) {
        EstadoSolicitud nuevoEstado = new EstadoSolicitud();
        nuevoEstado.setNombre(estadoDto.getNombre());
        nuevoEstado.setDescripcion(estadoDto.getDescripcion());
        EstadoSolicitud estadoGuardado = estadoSolicitudRepository.save(nuevoEstado);
        return mapearEstadoSolicitudADto(estadoGuardado);
    }

    public List<EstadoSolicitudDto> listarEstadosSolicitud() {
        List<EstadoSolicitud> estados = estadoSolicitudRepository.findAll();
        return estados.stream()
                .map(this::mapearEstadoSolicitudADto)
                .collect(Collectors.toList());
    }

    private EstadoSolicitudDto mapearEstadoSolicitudADto(EstadoSolicitud estado) {
        EstadoSolicitudDto dto = new EstadoSolicitudDto();
        dto.setIdEstado(estado.getId_estado_solicitud());
        dto.setNombre(estado.getNombre());
        dto.setDescripcion(estado.getDescripcion());
        return dto;
    }

    private TarifaDto mapearTarifaADto(Tarifa tarifa) {
        TarifaDto dto = new TarifaDto();
        dto.setId_tarifa(tarifa.getId_tarifa());
        dto.setValor_km(tarifa.getValor_km());
        dto.setValor_lts_combustible(tarifa.getValor_lts_combustible());
        return dto;
    }


    public SolicitudDto obtenerSolicitudPorId(Long id) {
        // 1. Buscar en BD
        Solicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Solicitud con ID " + id + " no encontrada.")); // Usa ResourceNotFoundException si la tienes

        // 2. Convertir a DTO (Usando el mapeador que corregimos antes)
        return mapearSolicitudASolicitudDto(solicitud);
    }

    public TarifaDto obtenerTarifaPorSolicitud(Long idSolicitud) {
        // 1. Buscar la solicitud
        Solicitud solicitud = solicitudRepository.findById(idSolicitud)
                .orElseThrow(() -> new ResourceNotFoundException("Solicitud no encontrada: " + idSolicitud));

        // 2. Verificar si tiene tarifa asignada
        if (solicitud.getFk_tarifa() == null) { // O 0 si usas primitivos
            throw new ResourceNotFoundException("La solicitud " + idSolicitud + " no tiene una tarifa asignada.");
        }

        // 3. Buscar la tarifa
        Tarifa tarifa = tarifaRepository.findById(solicitud.getFk_tarifa())
                .orElseThrow(() -> new ResourceNotFoundException("Tarifa " + solicitud.getFk_tarifa() + " no encontrada."));

        // 4. Mapear y devolver
        return mapearTarifaADto(tarifa);
    }

    @Transactional
    public SolicitudDto finalizarSolicitud(Long idSolicitud, FinalizarSolicitudDto dto) {
        // 1. Buscar la solicitud existente
        Solicitud solicitud = solicitudRepository.findById(idSolicitud)
                .orElseThrow(() -> new RuntimeException("Solicitud con ID " + idSolicitud + " no encontrada."));

        // 2. Actualizar los valores finales recibidos de Traslados
        // Si vienen nulos, ponemos 0.0 para evitar errores, o mantenemos el valor si lo prefieres.
        solicitud.setCosto_final(dto.getCostoFinal() != null ? dto.getCostoFinal() : 0.0);
        // Importante: conservar los decimales de minutos (no truncar a entero)
        solicitud.setTiempo_real(dto.getTiempoReal() != null ? dto.getTiempoReal() : 0.0);

        solicitud = solicitudRepository.save(solicitud);

        // 3. Registrar el Cambio de Estado (Cierre del ciclo)
        // Asegúrate de que "Entregada" exista en tu tabla ESTADOS_SOLICITUD
        EstadoSolicitud estadoFinal = estadoSolicitudRepository.findByNombre("Entregada")
                .orElseThrow(() -> new RuntimeException("Estado 'Entregada' no configurado en BD."));

        // 4. Cerrar historial anterior (si existe)
        HistorialEstadoSolicitud ultimoHistorial = historialEstadoSolicitudRepository.findUltimoPorSolicitud(idSolicitud);
        if (ultimoHistorial != null && ultimoHistorial.getFecha_fin() == null) {
            ultimoHistorial.setFecha_fin(LocalDateTime.now());
            historialEstadoSolicitudRepository.save(ultimoHistorial);
        }

        // 5. Crear nuevo historial
        HistorialEstadoSolicitud nuevoHistorial = new HistorialEstadoSolicitud();
        nuevoHistorial.setSolicitud(solicitud);
        nuevoHistorial.setEstadoSolicitud(estadoFinal);
        nuevoHistorial.setFecha_inicio(LocalDateTime.now());
        nuevoHistorial.setDescripcion("Entrega finalizada. Costos y tiempos reales calculados.");
        nuevoHistorial.setNombre(estadoFinal.getNombre());

        historialEstadoSolicitudRepository.save(nuevoHistorial);

        return mapearSolicitudASolicitudDto(solicitud);
    }
}
