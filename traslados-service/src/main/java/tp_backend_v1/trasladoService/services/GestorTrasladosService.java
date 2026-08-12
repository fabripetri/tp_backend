package tp_backend_v1.trasladoService.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import tp_backend_v1.trasladoService.dtos.*;
import tp_backend_v1.trasladoService.exceptions.ResourceNotFoundException;
import tp_backend_v1.trasladoService.gmaps.GmapsRoutingService;
import tp_backend_v1.trasladoService.gmaps.dtos.RutaDetalladaDto;
import tp_backend_v1.trasladoService.gmaps.dtos.RutaRequestDto;
import tp_backend_v1.trasladoService.gmaps.dtos.TramoGmapsDto;
import tp_backend_v1.trasladoService.gmaps.dtos.WaypointDto;
import tp_backend_v1.trasladoService.models.*;
import tp_backend_v1.trasladoService.repositories.*;

import java.util.*;
import jakarta.persistence.criteria.Predicate;
import java.util.stream.Collectors;

@Service
public class GestorTrasladosService {
    private final CamionRepository camionRepository;
    private final DepositoRepository depositoRepository;
    private final EstadoTramoRepository estadoTramoRepository;
    private final RutaRepository rutaRepository;
    private final TramoRepository tramoRepository;
    private final GmapsRoutingService gmapsRoutingService;
    private final WebClient webClient;

    @Value("${app.solicitudes-service.url}")
    private String solicitudesServiceUrl;
    
    @Value("${app.clientes-service.url}")
    private String clientesServiceUrl;

    @Autowired
    public GestorTrasladosService(CamionRepository camionRepository,
                                  DepositoRepository depositoRepository,
                                  EstadoTramoRepository estadoTramoRepository,
                                  RutaRepository rutaRepository,
                                  TramoRepository tramoRepository,
                                  GmapsRoutingService gmapsRoutingService,
                                  WebClient.Builder webClientBuilder) {

        this.camionRepository = camionRepository;
        this.depositoRepository = depositoRepository;
        this.estadoTramoRepository = estadoTramoRepository;
        this.rutaRepository = rutaRepository;
        this.tramoRepository = tramoRepository;
        this.gmapsRoutingService = gmapsRoutingService;
        // Importante: evitar usar baseUrl con una propiedad @Value que aún no fue inyectada
        // en el momento del constructor. Construimos el WebClient sin baseUrl y concatenamos
        // la URL completa al momento de invocar.
        this.webClient = webClientBuilder.build();
    }

    @Transactional
    public EstadoViajeContenedorDto obtenerEstadoActualContenedor(Long contenedorId) {
        // 1. Preguntar a solicitudes-service a qué solicitud pertenece el contenedor
        SolicitudDto solicitud = webClient.get()
                .uri(solicitudesServiceUrl + "/solicitudes/por-contenedor/" + contenedorId)
                .retrieve()
                .bodyToMono(SolicitudDto.class)
                .block(); // Usamos block() para esperar la respuesta

        if (solicitud == null) {
            throw new ResourceNotFoundException("No se encontró solicitud para el contenedor ID: " + contenedorId);
        }

        // 2. Buscar la ruta definitiva para esa solicitud
        Ruta rutaDefinitiva = rutaRepository.findByIdSolicitudAndDefinitiva(solicitud.getId_solicitud(), true)
                .orElseThrow(() -> new ResourceNotFoundException("No hay una ruta definitiva asignada para la solicitud ID: " + solicitud.getId_solicitud()));

        // 3. Encontrar el tramo actual (el primero no finalizado)
        Tramo tramoActual = rutaDefinitiva.getTramos().stream()
                .filter(t -> !t.getEstado_tramo().getNombre().equalsIgnoreCase("Finalizado"))
                .min(Comparator.comparing(Tramo::getNumero_tramo))
                .orElse(null); // Será null si todos los tramos están finalizados

        // 4. Construir la respuesta
        EstadoViajeContenedorDto estadoDto = new EstadoViajeContenedorDto();
        estadoDto.setIdContenedor(contenedorId);
        estadoDto.setIdSolicitud(solicitud.getId_solicitud());
        estadoDto.setIdRuta(rutaDefinitiva.getId_ruta());

        if (tramoActual == null) {
            estadoDto.setEstado("Entregado");
            estadoDto.setUbicacion("El viaje ha finalizado.");
        } else {
            estadoDto.setEstado(tramoActual.getEstado_tramo().getNombre());
            estadoDto.setUbicacion("En Tramo " + tramoActual.getNumero_tramo() + " de " + rutaDefinitiva.getCantidad_tramos());
        }

        return estadoDto;
    }

    @Transactional
    public void generarRutaParaSolicitud(SolicitudYTarifaDto solicitudYTarifaDto) {
        SolicitudDto solicitudDto = solicitudYTarifaDto.getSolicitud();
        TarifaDto tarifaDto = solicitudYTarifaDto.getTarifa();
        generarYGuardarRuta(solicitudDto, tarifaDto, true);
        generarYGuardarRuta(solicitudDto, tarifaDto, false);
    }

    private void generarYGuardarRuta(SolicitudDto solicitudDto, TarifaDto tarifaDto, boolean conWaypoints) {

        RutaRequestDto rutaRequest = new RutaRequestDto();
        // Validaciones y parseo seguro
        double origenLat = parsearCoordenadaOBadRequest("latitudOrigen", solicitudDto.getLatitudOrigen());
        double origenLng = parsearCoordenadaOBadRequest("longitudOrigen", solicitudDto.getLongitudOrigen());
        double destinoLat = parsearCoordenadaOBadRequest("latitudDestino", solicitudDto.getLatitudDestino());
        double destinoLng = parsearCoordenadaOBadRequest("longitudDestino", solicitudDto.getLongitudDestino());

        rutaRequest.setOrigenLat(origenLat);
        rutaRequest.setOrigenLng(origenLng);
        rutaRequest.setDestinoLat(destinoLat);
        rutaRequest.setDestinoLng(destinoLng);

        // Cargar depósitos si la ruta es con paradas intermedias
        List<Deposito> depositos = new ArrayList<>();
        if (conWaypoints) {
            depositos = depositoRepository.findAll();
            rutaRequest.setWaypoints(depositos.stream().map(deposito -> {
                WaypointDto wp = new WaypointDto();
                wp.setLat(deposito.getLatitud());
                wp.setLng(deposito.getLongitud());
                return wp;
            }).collect(Collectors.toList()));
        } else {
            rutaRequest.setWaypoints(new ArrayList<>());
        }

        try {
            // 1. Llamada a la API externa (Google Maps Service)
            RutaDetalladaDto rutaCalculada = gmapsRoutingService.calcularRutaOptimizada(rutaRequest);

            // 2. Creación de la Entidad Ruta
            Ruta nuevaRuta = new Ruta();
            nuevaRuta.setId_solicitud(solicitudDto.getId_solicitud());

            nuevaRuta.setLatitud_origen(rutaRequest.getOrigenLat());
            nuevaRuta.setLongitud_origen(rutaRequest.getOrigenLng());
            nuevaRuta.setLatitud_destino(rutaRequest.getDestinoLat());
            nuevaRuta.setLongitud_destino(rutaRequest.getDestinoLng());
            nuevaRuta.setDefinitiva(false); // Es tentativa
            nuevaRuta.setCantidad_depositos(conWaypoints ? depositos.size() : 0);
            nuevaRuta.setCantidad_tramos(rutaCalculada.getTramos().size());

            // 3. Creación de los Tramos y Cálculo de Costos
            // Acumuladores de totales de la ruta
            double costoTotalRuta = 0.0;
            double tiempoTotalRuta = 0.0; // en segundos
            for (int i = 0; i < rutaCalculada.getTramos().size(); i++) {
                TramoGmapsDto tramoGmaps = rutaCalculada.getTramos().get(i);
                Tramo nuevoTramo = new Tramo();

                // Relación bidireccional (importante para guardar en cascada)
                nuevoTramo.setRuta(nuevaRuta);

                nuevoTramo.setNumero_tramo(i + 1);
                nuevoTramo.setLatitud_origen(tramoGmaps.getLatLngInicio().getLat());
                nuevoTramo.setLongitud_origen(tramoGmaps.getLatLngInicio().getLng());
                nuevoTramo.setLatitud_destino(tramoGmaps.getLatLngFin().getLat());
                nuevoTramo.setLongitud_destino(tramoGmaps.getLatLngFin().getLng());

                // --- LÓGICA DE PRECIOS ---
                double distancia_km = tramoGmaps.getDistanciaMetros() / 1000.0;

                // A. Costo Base por KM (del tarifario)
                double costoBase = distancia_km * tarifaDto.getValor_km();

                // C. Costo de Estadía (Solo si el destino del tramo es un depósito)
                double costoEstadia = 0.0;

                // Buscamos si el punto final de este tramo coincide con un depósito conocido
                Deposito depositoDestino = buscarDepositoPorCoordenadas(
                        tramoGmaps.getLatLngFin().getLat(),
                        tramoGmaps.getLatLngFin().getLng(),
                        depositos
                );

                if (depositoDestino != null) {
                    // Sumamos el costo diario del depósito (asumiendo 1 día de estadía para el cálculo)
                    costoEstadia = depositoDestino.getCosto_estadia_diario(); // Asegúrate que tu entidad tenga este getter

                    // Guardamos la relación para saber que este tramo termina en un depósito
                    nuevoTramo.setDeposito_destino(depositoDestino);

                    // Configuramos el tipo de tramo
                    nuevoTramo.setTipo("TRAMO_A_DEPOSITO");
                } else {
                    // Si no es depósito, es un tramo final o directo
                    nuevoTramo.setTipo(conWaypoints ? "TRAMO_FINAL" : "TRAMO_DIRECTO");
                }

                // D. Suma Total Aproximada
                nuevoTramo.setCosto_aproximado(costoBase + costoEstadia);

                // Acumular costo del tramo al costo total de la ruta
                costoTotalRuta += nuevoTramo.getCosto_aproximado();

                // Acumular duración del tramo (en segundos) al tiempo total de la ruta
                // TramoGmapsDto expone la duración en segundos
                if (tramoGmaps.getDuracionSegundos() != 0) {
                    tiempoTotalRuta += tramoGmaps.getDuracionSegundos();
                }

                // E. Estado Inicial
                EstadoTramo estadoEstimado = estadoTramoRepository.findByNombre("Estimado")
                        .orElseThrow(() -> new RuntimeException("Estado 'Estimado' no encontrado en la BD"));
                nuevoTramo.setEstado_tramo(estadoEstimado);

                // Añadir a la lista de la ruta
                if (nuevaRuta.getTramos() == null) {
                    nuevaRuta.setTramos(new ArrayList<>());
                }
                nuevaRuta.getTramos().add(nuevoTramo);
            }

            // 3.b Asignar totales acumulados a la entidad Ruta antes de guardar
            nuevaRuta.setCosto_estimado(costoTotalRuta);
            // Guardar tiempo estimado en minutos (si tu modelo usa otra unidad, ajusta aquí)
            nuevaRuta.setTiempo_estimado(tiempoTotalRuta / 60.0);

            // 4. Guardado en Cascada (Guarda Ruta y todos sus Tramos)
            rutaRepository.save(nuevaRuta);
            System.out.println("Ruta tentativa generada y guardada con éxito. ID Solicitud: " + solicitudDto.getId_solicitud());

        } catch (Exception e) {
            System.err.println("----------- ERROR AL CALCULAR RUTA (conWaypoints=" + conWaypoints + ") -----------");
            e.printStackTrace();
            System.err.println("-------------------------------------------------");
        }
    }

    private double parsearCoordenadaOBadRequest(String campo, String valor) {
        if (valor == null || valor.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Campo '" + campo + "' es obligatorio");
        }
        try {
            return Double.parseDouble(valor.trim());
        } catch (NumberFormatException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Campo '" + campo + "' debe ser numérico válido", ex);
        }
    }

    // --- MÉTODO AUXILIAR ---
    private Deposito buscarDepositoPorCoordenadas(double lat, double lng, List<Deposito> depositos) {
        double margenError = 0.0001; // Margen pequeño para comparar coordenadas double
        return depositos.stream()
                .filter(d -> Math.abs(d.getLatitud() - lat) < margenError &&
                        Math.abs(d.getLongitud() - lng) < margenError)
                .findFirst()
                .orElse(null);
    }

    @Transactional
    public RutaDto asignarRutaDefinitiva(Long idSolicitud, Long idRuta) {
        rutaRepository.findByIdSolicitudAndDefinitiva(idSolicitud, true)
                .ifPresent(rutaAntigua -> {
                    if (!rutaAntigua.getId_ruta().equals(idRuta)) {
                        rutaAntigua.setEs_definitiva(false);
                        rutaRepository.save(rutaAntigua);
                    }
                });

        Ruta nuevaRutaDefinitiva = rutaRepository.findById(idRuta)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la ruta con ID: " + idRuta));

        if (!nuevaRutaDefinitiva.getId_solicitud().equals(idSolicitud)) {
            throw new IllegalStateException("La ruta con ID " + idRuta + " no pertenece a la solicitud con ID " + idSolicitud);
        }

        nuevaRutaDefinitiva.setEs_definitiva(true);
        Ruta rutaGuardada = rutaRepository.save(nuevaRutaDefinitiva);

        // Al asignar ruta definitiva: programar solicitud con estimados y estado "Programada"
        try {
            Map<String, Object> body = new HashMap<>();
            if (rutaGuardada.getCosto_estimado() != null) {
                body.put("costo_estimado", rutaGuardada.getCosto_estimado());
            }
            if (rutaGuardada.getTiempo_estimado() != null) {
                body.put("tiempo_estimado", rutaGuardada.getTiempo_estimado());
            }

            webClient.patch()
                    .uri(solicitudesServiceUrl + "/solicitudes/" + idSolicitud + "/programar")
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
        } catch (Exception ex) {
            // No impedir que la ruta quede como definitiva, pero informar adecuadamente
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "No se pudo programar la solicitud en solicitudes-service para la solicitud ID: " + idSolicitud);
        }

        return RutaToDto(rutaGuardada);
    }

    public CamionDto registrarCamion(CamionDto crearCamionDto) {
        Camion camion = this.DtoToCamion(crearCamionDto);
        camionRepository.save(camion);
        return this.CamionToDto(camion);
    }

    public List<CamionDto> listarCamionesFiltrando(Optional<Boolean> disponible,
                                                   Optional<Double> capacidadMinKg,
                                                   Optional<Double> capacidadMinVolumen) {
        Specification<Camion> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            disponible.ifPresent(aBoolean -> predicates.add(cb.equal(root.get("disponibilidad"), aBoolean)));
            capacidadMinKg.ifPresent(aDouble -> predicates.add(cb.greaterThanOrEqualTo(root.get("capacidadKg"), aDouble)));
            capacidadMinVolumen.ifPresent(aDouble -> predicates.add(cb.greaterThanOrEqualTo(root.get("capacidadVolumenM3"), aDouble)));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        List<Camion> camiones = camionRepository.findAll(spec);
        return camiones.stream()
                .map(this::CamionToDto)
                .toList();
    }

    public CamionDto obtenerCamionPorId(Long id) {
        Optional<Camion> camionOptional = camionRepository.findById(id);
        Camion camionEncontrado = camionOptional.orElseThrow(
                () -> new ResourceNotFoundException("No se encontró un camión con el ID: " + id)
        );
        return this.CamionToDto(camionEncontrado);
    }

    public CamionDto actualizarCamion(Long id, CamionDto camionDto) {
        Optional<Camion> camionActualizar = camionRepository.findById(id);
        if (camionActualizar.isPresent()) {
            Camion camion = camionActualizar.get();
            camion.setPatente(camionDto.getPatente());
            camion.setNombre_transportista(camionDto.getNombre_transportista());
            camion.setTelefono_transportista(camionDto.getTelefono_transportista());
            camion.setCapacidad_kg(camionDto.getCapacidad_kg());
            camion.setCosto_base_km(camionDto.getCosto_base_km());
            camion.setDisponibilidad(Boolean.TRUE.equals(camionDto.getDisponibilidad()));
            camion.setCapacidad_volumen_m3(camionDto.getCapacidad_volumen_m3());
            camion.setConsumo_combustible_km(camionDto.getConsumo_combustible_km());
            camionRepository.save(camion);
            return this.CamionToDto(camion);
        }
        return null;
    }

    public DepositoDto registrarDeposito(DepositoDto crearDepositoDto) {
        Deposito deposito = new Deposito();
        deposito.setNombre(crearDepositoDto.getNombre());
        deposito.setDireccion_textual(crearDepositoDto.getDireccion_textual());
        deposito.setLatitud(crearDepositoDto.getLatitud());
        deposito.setLongitud(crearDepositoDto.getLongitud());
        deposito.setCosto_estadia_diario(crearDepositoDto.getCosto_estadia_diario());
        depositoRepository.save(deposito);
        return crearDepositoDto;
    }

    public List<DepositoDto> listarDepositos() {
        List<Deposito> depositos = depositoRepository.findAll();
        return depositos.stream().map(this::DepositoToDto).toList();
    }

    public DepositoDto obtenerDepositoPorId(Long id) {
        Optional<Deposito> depositoOptional = depositoRepository.findById(id);
        if (depositoOptional.isPresent()) {
            return DepositoToDto(depositoOptional.get());
        } else {
            throw new ResourceNotFoundException("No se encontró un depósito con el ID: " + id);
        }
    }

    public DepositoDto actualizarDeposito(Long id, DepositoDto depositoDto) {
        Deposito deposito = depositoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró un depósito con el ID: " + id));
        if (depositoDto.getNombre() != null) {
            deposito.setNombre(depositoDto.getNombre());
        }
        if (depositoDto.getDireccion_textual() != null) {
            deposito.setDireccion_textual(depositoDto.getDireccion_textual());
        }
        if (depositoDto.getLatitud() != null) {
            deposito.setLatitud(depositoDto.getLatitud());
        }
        if (depositoDto.getLongitud() != null) {
            deposito.setLongitud(depositoDto.getLongitud());
        }
        if (depositoDto.getCosto_estadia_diario() != null) {
            deposito.setCosto_estadia_diario(depositoDto.getCosto_estadia_diario());
        }
        Deposito depositoGuardado = depositoRepository.save(deposito);
        return DepositoToDto(depositoGuardado);
    }

    public List<RutaDto> obtenerRutasPorSolicitud(Long solicitudId) {
        List<Ruta> rutas = rutaRepository.findAllByIdSolicitud(solicitudId);
        return rutas.stream().map(this::RutaToDto).collect(Collectors.toList());
    }

    public TramoDto crearTramo(CrearTramoDto crearTramoDto) {
        Ruta ruta = rutaRepository.findById(crearTramoDto.getId_ruta())
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la ruta con ID: " + crearTramoDto.getId_ruta()));
        Camion camion = camionRepository.findById(crearTramoDto.getId_camion())
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el camión con ID: " + crearTramoDto.getId_camion()));
        EstadoTramo estadoTramo = estadoTramoRepository.findById(crearTramoDto.getId_estado_tramo())
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el estado de tramo con ID: " + crearTramoDto.getId_estado_tramo()));
        Deposito depositoOrigen = null;
        if (crearTramoDto.getId_deposito_origen() != null) {
            depositoOrigen = depositoRepository.findById(crearTramoDto.getId_deposito_origen())
                    .orElseThrow(() -> new ResourceNotFoundException("No se encontró el depósito de origen con ID: " + crearTramoDto.getId_deposito_origen()));
        }
        Deposito depositoDestino = null;
        if (crearTramoDto.getId_deposito_destino() != null) {
            depositoDestino = depositoRepository.findById(crearTramoDto.getId_deposito_destino())
                    .orElseThrow(() -> new ResourceNotFoundException("No se encontró el depósito de destino con ID: " + crearTramoDto.getId_deposito_destino()));
        }
        Tramo nuevoTramo = new Tramo();
        nuevoTramo.setRuta(ruta);
        nuevoTramo.setCamion(camion);
        nuevoTramo.setEstado_tramo(estadoTramo);
        nuevoTramo.setDeposito_origen(depositoOrigen);
        nuevoTramo.setDeposito_destino(depositoDestino);
        nuevoTramo.setNumero_tramo(crearTramoDto.getNumero_tramo());
        nuevoTramo.setCosto_aproximado(crearTramoDto.getCosto_aproximado());
        nuevoTramo.setCosto_real(crearTramoDto.getCosto_real());
        if (crearTramoDto.getFecha_hora_inicio() != null) {
            nuevoTramo.setFecha_hora_inicio(java.time.LocalDateTime.parse(crearTramoDto.getFecha_hora_inicio()));
        }
        if (crearTramoDto.getFecha_hora_fin() != null) {
            nuevoTramo.setFecha_hora_fin(java.time.LocalDateTime.parse(crearTramoDto.getFecha_hora_fin()));
        }
        nuevoTramo.setTipo(crearTramoDto.getTipo());
        nuevoTramo.setLatitud_origen(crearTramoDto.getLatitud_origen());
        nuevoTramo.setLongitud_origen(crearTramoDto.getLongitud_origen());
        nuevoTramo.setLatitud_destino(crearTramoDto.getLatitud_destino());
        nuevoTramo.setLongitud_destino(crearTramoDto.getLongitud_destino());
        Tramo guardado = tramoRepository.save(nuevoTramo);
        return TramoToDto(guardado);
    }

    public TramoDetalleDto obtenerTramoDetalladoPorId(Long id) {
        Tramo tramo = tramoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró un tramo con el ID: " + id));
        TramoDetalleDto detalle = new TramoDetalleDto();
        if (tramo.getRuta() != null) {
            detalle.setRuta(RutaToDto(tramo.getRuta()));
        }
        if (tramo.getCamion() != null) {
            detalle.setCamion(CamionToDto(tramo.getCamion()));
        }
        if (tramo.getDeposito_origen() != null) {
            detalle.setDeposito_origen(DepositoToDto(tramo.getDeposito_origen()));
        }
        if (tramo.getDeposito_destino() != null) {
            detalle.setDeposito_destino(DepositoToDto(tramo.getDeposito_destino()));
        }
        detalle.setEstado_tramo(new EstadoTramoDto());
        detalle.setNumero_tramo(tramo.getNumero_tramo());
        return detalle;
    }

    public TramoDto iniciarTramo(Long id) {
        // 1) Buscar tramo
        Tramo tramo = tramoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró un tramo con el ID: " + id));

        // 2) Validar que tenga camión asignado
        if (tramo.getCamion() == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "No se puede iniciar el tramo sin un camión asignado");
        }

        // 3) Cambiar estado a 'Iniciado' y setear fecha de inicio si no estaba
        EstadoTramo estadoIniciado = estadoTramoRepository.findByNombre("Iniciado")
                .orElseThrow(() -> new IllegalStateException("Estado 'Iniciado' no encontrado"));
        tramo.setEstado_tramo(estadoIniciado);
        if (tramo.getFecha_hora_inicio() == null) {
            tramo.setFecha_hora_inicio(java.time.LocalDateTime.now());
        }

        // 4) Persistir el tramo
        Tramo guardado = tramoRepository.save(tramo);

        // 5) Notificar a solicitudes-service para poner la solicitud "En Transito"
        try {
            if (tramo.getRuta() == null || tramo.getRuta().getId_solicitud() == null) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                        "El tramo no está vinculado a una solicitud válida.");
            }
            Long idSolicitud = tramo.getRuta().getId_solicitud();

            webClient.patch()
                    .uri(solicitudesServiceUrl + "/solicitudes/" + idSolicitud + "/en-transito")
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
        } catch (ResponseStatusException ex) {
            // Error interno de datos (no remoto)
            throw ex;
        } catch (Exception ex) {
            // No impedir que el tramo quede iniciado, pero informar el problema de sincronización
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "No se pudo actualizar la solicitud a 'En Transito' en solicitudes-service para la solicitud ID: "
                            + (tramo.getRuta() != null ? tramo.getRuta().getId_solicitud() : "desconocida"));
        }

        return TramoToDto(guardado);
    }

    @Transactional
    public TramoDto finalizarTramo(Long id) {
        Tramo tramo = tramoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró un tramo con el ID: " + id));

        // 0. Validación: el tramo debe haberse iniciado previamente
        if (tramo.getFecha_hora_inicio() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "No se puede finalizar un tramo que no fue iniciado previamente");
        }

        // 1. Establecer fecha fin inmediatamente si no existe
        if (tramo.getFecha_hora_fin() == null) {
            tramo.setFecha_hora_fin(java.time.LocalDateTime.now());
        }

        // 2. Obtener datos necesarios del camión
        Camion camion = tramo.getCamion();
        if (camion == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El tramo no tiene camión asignado" +
                    " para calcular costos.");
        }

        // 3. Calcular Distancia Real (Haversine)
        double distanciaKm = haversineDistanceKm(
                safe(tramo.getLatitud_origen()),
                safe(tramo.getLongitud_origen()),
                safe(tramo.getLatitud_destino()),
                safe(tramo.getLongitud_destino())
        );

        // 4. OBTENER TARIFA (Nueva lógica optimizada: 1 sola llamada a Solicitudes)
        if (tramo.getRuta() == null || tramo.getRuta().getId_solicitud() == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "El tramo no está" +
                    " vinculado a una solicitud válida.");
        }
        Long idSolicitud = tramo.getRuta().getId_solicitud();

        TarifaDto tarifaAplicable;

        try {
            tarifaAplicable = webClient.get()
                    .uri(solicitudesServiceUrl + "/tarifas/solicitud/" + idSolicitud)
                    .retrieve()
                    .bodyToMono(TarifaDto.class)
                    .block();
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No se pudo obtener" +
                    " la tarifa para la solicitud ID: " + idSolicitud);
        }

        if (tarifaAplicable == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "La tarifa recibida es nula.");
        }

        double valorCombustible = nvl(tarifaAplicable.getValor_lts_combustible());

        // 5. Cálculo del costo de transporte (en movimiento)
        double costoKmCamion = distanciaKm * nvl(camion.getCosto_base_km());
        double consumoPorKm = nvl(camion.getConsumo_combustible_km());
        double costoCombustible = distanciaKm * consumoPorKm * valorCombustible;

        // 6. Cálculo del costo de estadía (solo si sale de un depósito)
        double costoEstadia = 0.0;
        if (tramo.getDeposito_origen() != null) {
            Tramo tramoAnterior = findTramoAnteriorParaDeposito(tramo);

            // Si existe un tramo previo que nos dejó en este depósito
            if (tramoAnterior != null && tramoAnterior.getFecha_hora_fin() != null && tramo.getFecha_hora_inicio() != null) {
                long dias = java.time.Duration.between(tramoAnterior.getFecha_hora_fin(), tramo.getFecha_hora_inicio()).toDays();
                if (dias < 1) dias = 1; // Se cobra mínimo 1 día

                Double costoDiario = tramo.getDeposito_origen().getCosto_estadia_diario();
                costoEstadia = nvl(costoDiario) * dias;
            }
        }

        // 7. Persistencia: Costo Real Total y Estado
        double costoTotal = costoKmCamion + costoCombustible + costoEstadia;
        tramo.setCosto_real(costoTotal);

        EstadoTramo estadoFinalizado = estadoTramoRepository.findByNombre("Finalizado")
                .orElseThrow(() -> new IllegalStateException("Estado 'Finalizado' no configurado en BD"));
        tramo.setEstado_tramo(estadoFinalizado);

        // 8. Persistir tramo
        Tramo guardado = tramoRepository.save(tramo);

        // 9. Si es el último tramo de la ruta: actualizar Ruta y Solicitud con costo/tiempo reales totales
        if (esUltimoTramoDeLaRuta(tramo)) {
            // Liberar camión
            camion.setDisponibilidad(true);
            camionRepository.save(camion);

            Ruta ruta = tramo.getRuta();
            if (ruta != null) {
                // Asegurar tener los tramos de la ruta
                List<Tramo> tramosRuta = ruta.getTramos();
                if (tramosRuta == null || tramosRuta.isEmpty()) {
                    tramosRuta = tramoRepository.findAll().stream()
                            .filter(t -> t.getRuta() != null && t.getRuta().getId_ruta().equals(ruta.getId_ruta()))
                            .toList();
                }

                // Calcular costo total de la ruta a partir de los costos reales de cada tramo
                double costoTotalRuta = tramosRuta.stream()
                        .map(Tramo::getCosto_real)
                        .filter(Objects::nonNull)
                        .mapToDouble(Double::doubleValue)
                        .sum();

                // Calcular tiempo total real de la ruta (en MINUTOS con decimales):
                // desde el inicio del primer tramo al fin del último
                java.time.LocalDateTime inicioMin = tramosRuta.stream()
                        .map(Tramo::getFecha_hora_inicio)
                        .filter(Objects::nonNull)
                        .min(java.util.Comparator.naturalOrder())
                        .orElse(tramo.getFecha_hora_inicio());
                java.time.LocalDateTime finMax = tramosRuta.stream()
                        .map(Tramo::getFecha_hora_fin)
                        .filter(Objects::nonNull)
                        .max(java.util.Comparator.naturalOrder())
                        .orElse(tramo.getFecha_hora_fin());

                double minutosTotales = 0.0;
                if (inicioMin != null && finMax != null) {
                    long segundos = java.time.Duration.between(inicioMin, finMax).getSeconds();
                    minutosTotales = segundos / 60.0; // minutos con decimales
                }

                // Actualizar y persistir Ruta
                ruta.setCosto_real(costoTotalRuta);
                ruta.setTiempo_real(minutosTotales);
                rutaRepository.save(ruta);

                // Notificar a solicitudes-service para actualizar solicitud (costo_final y tiempo_real)
                if (ruta.getId_solicitud() != null) {
                    Map<String, Object> body = new HashMap<>();
                    body.put("tiempo_real", minutosTotales);
                    body.put("costo_final", costoTotalRuta);
                    try {
                        webClient.patch()
                                .uri(solicitudesServiceUrl + "/solicitudes/" + ruta.getId_solicitud() + "/finalizacion")
                                .bodyValue(body)
                                .retrieve()
                                .bodyToMono(Void.class)
                                .block();
                    } catch (Exception e) {
                        // No impedir finalizar el tramo, pero informar adecuadamente
                        throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                                "No se pudo actualizar la solicitud en solicitudes-service para la ruta de la solicitud ID: "
                                        + ruta.getId_solicitud());
                    }
                    // Nota: el endpoint /finalizacion en solicitudes-service también marca la solicitud como 'Entregada'.
                }
            }
        }

        return TramoToDto(guardado);
    }

    public List<TramoDto> listarTramos(Optional<Long> camionId, Optional<Boolean> asignado) {
        List<Tramo> tramos = tramoRepository.findAll();
        if (camionId.isPresent()) {
            Long idCamion = camionId.get();
            tramos = tramos.stream()
                    .filter(t -> t.getCamion() != null && t.getCamion().getId_camion().equals(idCamion))
                    .toList();
        }
        if (asignado.isPresent()) {
            boolean debeEstarAsignado = asignado.get();
            tramos = tramos.stream()
                    .filter(t -> (t.getCamion() != null) == debeEstarAsignado)
                    .toList();
        }
        return tramos.stream().map(this::TramoToDto).toList();
    }

    // ===== Helpers privados para finalizar tramo =====
    private double haversineDistanceKm(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371.0; // Radio de la Tierra en km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    private double safe(Double value) {
        if (value == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Coordenadas del tramo incompletas");
        }
        return value;
    }

    private double nvl(Double value) {
        return value == null ? 0.0 : value;
    }

    private Tramo findTramoAnteriorParaDeposito(Tramo actual) {
        if (actual == null || actual.getRuta() == null || actual.getDeposito_origen() == null) return null;
        Long depositoOrigenId = actual.getDeposito_origen().getId_deposito();
        Integer numeroActual = actual.getNumero_tramo();
        if (depositoOrigenId == null || numeroActual == null) return null;
        List<Tramo> tramosRuta = actual.getRuta().getTramos();
        if (tramosRuta == null || tramosRuta.isEmpty()) return null;
        return tramosRuta.stream()
                .filter(t -> t.getNumero_tramo() != null && t.getNumero_tramo() < numeroActual)
                .filter(t -> t.getDeposito_destino() != null && t.getDeposito_destino().getId_deposito() != null)
                .filter(t -> depositoOrigenId.equals(t.getDeposito_destino().getId_deposito()))
                .max(Comparator.comparing(Tramo::getNumero_tramo))
                .orElse(null);
    }

    private boolean esUltimoTramoDeLaRuta(Tramo actual) {
        if (actual == null || actual.getRuta() == null) return false;
        List<Tramo> tramos = actual.getRuta().getTramos();
        if (tramos == null || tramos.isEmpty() || actual.getNumero_tramo() == null) return false;
        Integer maxNumero = tramos.stream()
                .map(Tramo::getNumero_tramo)
                .filter(Objects::nonNull)
                .max(Integer::compareTo)
                .orElse(actual.getNumero_tramo());
        return actual.getNumero_tramo().equals(maxNumero);
    }

    public Set<Long> getContenedoresEnDeposito(Long idDeposito) {
        EstadoTramo finalizado = estadoTramoRepository.findByNombre("Finalizado")
                .orElseThrow(() -> new IllegalStateException("Estado 'Finalizado' no encontrado"));
        EstadoTramo asignado = estadoTramoRepository.findByNombre("Asignado")
                .orElseThrow(() -> new IllegalStateException("Estado 'Asignado' no encontrado"));
        EstadoTramo iniciado = estadoTramoRepository.findByNombre("Iniciado")
                .orElseThrow(() -> new IllegalStateException("Estado 'Iniciado' no encontrado"));
        Set<Long> contenedoresQueLlegaron = tramoRepository.findContenedoresLlegados(idDeposito, finalizado);
        Set<Long> contenedoresQueSalieron = tramoRepository.findContenedoresSalidos(idDeposito, List.of(asignado, iniciado));
        Set<Long> contenedoresEnDeposito = new HashSet<>(contenedoresQueLlegaron);
        contenedoresEnDeposito.removeAll(contenedoresQueSalieron);
        contenedoresQueLlegaron.removeAll(contenedoresQueSalieron);
        return contenedoresQueLlegaron;
    }

    public CamionDto CamionToDto(Camion camion){
        CamionDto camionDto = new CamionDto();
        camionDto.setPatente(camion.getPatente());
        camionDto.setNombre_transportista(camion.getNombre_transportista());
        camionDto.setTelefono_transportista(camion.getTelefono_transportista());
        camionDto.setCapacidad_kg(camion.getCapacidad_kg());
        camionDto.setCosto_base_km(camion.getCosto_base_km());
        camionDto.setDisponibilidad(camion.isDisponibilidad());
        camionDto.setCapacidad_volumen_m3(camion.getCapacidad_volumen_m3());
        camionDto.setConsumo_combustible_km(camion.getConsumo_combustible_km());
        return camionDto;
    }

    public Camion DtoToCamion(CamionDto camionDto){
        Camion camion = new Camion();
        camion.setPatente(camionDto.getPatente());
        camion.setNombre_transportista(camionDto.getNombre_transportista());
        camion.setTelefono_transportista(camionDto.getTelefono_transportista());
        camion.setCapacidad_kg(camionDto.getCapacidad_kg());
        camion.setCosto_base_km(camionDto.getCosto_base_km());
        camion.setDisponibilidad(Boolean.TRUE.equals(camionDto.getDisponibilidad()));
        camion.setCapacidad_volumen_m3(camionDto.getCapacidad_volumen_m3());
        camion.setConsumo_combustible_km(camionDto.getConsumo_combustible_km());
        return camion;
    }

    private TramoDto TramoToDto(Tramo tramo) {

        TramoDto dto = new TramoDto();
        dto.setId_tramo(tramo.getId_tramo());
        dto.setNumero_tramo(tramo.getNumero_tramo());
        dto.setLatitud_origen(tramo.getLatitud_origen());
        dto.setLongitud_origen(tramo.getLongitud_origen());
        dto.setLatitud_destino(tramo.getLatitud_destino());
        dto.setLongitud_destino(tramo.getLongitud_destino());
        dto.setTipo(tramo.getTipo());
        dto.setCosto_aproximado(tramo.getCosto_aproximado());
        dto.setCosto_real(tramo.getCosto_real());

        if (tramo.getFecha_hora_inicio() != null) {
            dto.setFecha_hora_inicio(tramo.getFecha_hora_inicio().toString());
        }
        if (tramo.getFecha_hora_fin() != null) {
            dto.setFecha_hora_fin(tramo.getFecha_hora_fin().toString());
        }

        // --- NUEVA LÓGICA: INCLUIR EL CAMIÓN ---
        if (tramo.getCamion() != null) {
            // Reutilizamos tu método CamionToDto existente
            dto.setCamion(this.CamionToDto(tramo.getCamion()));
        }

        // Opcional: También es útil devolver el estado del tramo
        if (tramo.getEstado_tramo() != null) {
            // Asegúrate de tener este campo en tu DTO si quieres verlo
            dto.setEstado(tramo.getEstado_tramo().getNombre());
        }

        return dto;
    }

    public TramoDto asignarCamion(Long idTramo, Long idCamion) {
        // Compatibilidad: delega a la nueva lógica completa
        return asignarCamionATramo(idTramo, idCamion);
    }

    public TramoDto asignarCamionATramo(Long idTramo, Long idCamion) {
        Tramo tramo = tramoRepository.findById(idTramo)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró un tramo con el ID: " + idTramo));

        Camion camion = camionRepository.findById(idCamion)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró un camión con el ID: " + idCamion));

        if (!camion.isDisponibilidad()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El camión no está disponible para asignación");
        }

        Ruta ruta = tramo.getRuta();
        if (ruta == null || ruta.getId_solicitud() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El tramo no tiene una ruta asociada con solicitud");
        }
        Long idSolicitud = ruta.getId_solicitud();

        // Nueva validación: la asignación de camión solo es posible si la solicitud tiene
        // una ruta definitiva y el tramo pertenece a esa ruta definitiva.
        Ruta rutaDefinitiva = rutaRepository.findByIdSolicitudAndDefinitiva(idSolicitud, true)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "La solicitud no tiene una ruta definitiva asignada; no se puede asignar un camión al tramo"));

        if (!rutaDefinitiva.getId_ruta().equals(ruta.getId_ruta())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El tramo no pertenece a la ruta definitiva asignada a la solicitud");
        }

        // Paso A: obtener la solicitud con su contenedor
        SolicitudDto solicitudDto = webClient.get()
                .uri(solicitudesServiceUrl + "/solicitudes/" + idSolicitud)
                .retrieve()
                .bodyToMono(SolicitudDto.class)
                .block();

        if (solicitudDto == null || solicitudDto.getFkContenedor() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No fue posible obtener el contenedor asociado a la solicitud " + idSolicitud);
        }
        Long idContenedor = solicitudDto.getFkContenedor();

        // Paso B: obtener datos del contenedor desde clientes-service
        ContenedorDto contenedorDto = webClient.get()
                .uri(clientesServiceUrl + "/contenedores/" + idContenedor)
                .retrieve()
                .bodyToMono(ContenedorDto.class)
                .block();

        if (contenedorDto == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No fue posible obtener datos del contenedor " + idContenedor);
        }

        Double peso = contenedorDto.getPeso_kg();
        Double volumen = contenedorDto.getVolumen_m3();

        if (peso == null || volumen == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El contenedor no posee datos de peso/volumen para validar");
        }

        if (camion.getCapacidad_kg() < peso || camion.getCapacidad_volumen_m3() < volumen) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El camión no tiene capacidad suficiente para el contenedor");
        }

        // Persistencia: asignar camión, estado "Asignado", marcar no disponible
        EstadoTramo estadoAsignado = estadoTramoRepository.findByNombre("Asignado")
                .orElseThrow(() -> new IllegalStateException("Estado 'Asignado' no encontrado"));

        tramo.setCamion(camion);
        tramo.setEstado_tramo(estadoAsignado);
        camion.setDisponibilidad(false);

        camionRepository.save(camion);
        Tramo guardado = tramoRepository.save(tramo);
        return TramoToDto(guardado);
    }

    public DepositoDto DepositoToDto(Deposito deposito){
        DepositoDto depositoDto = new DepositoDto();
        depositoDto.setNombre(deposito.getNombre());
        depositoDto.setDireccion_textual(deposito.getDireccion_textual());
        depositoDto.setLatitud(deposito.getLatitud());
        depositoDto.setLongitud(deposito.getLongitud());
        depositoDto.setCosto_estadia_diario(deposito.getCosto_estadia_diario());
        return depositoDto;
    }

    public RutaDto RutaToDto(Ruta ruta){
        RutaDto rutaDto = new RutaDto();
        rutaDto.setId_ruta(ruta.getId_ruta());
        rutaDto.setId_solicitud(ruta.getId_solicitud());
        rutaDto.setCantidadDepositos(ruta.getCantidadDepositos());
        rutaDto.setCantidadTramos(ruta.getCantidadTramos());
        rutaDto.setLatitudOrigen(ruta.getLatitud_origen());
        rutaDto.setLongitudOrigen(ruta.getLongitud_origen());
        rutaDto.setLatitudDestino(ruta.getLatitud_destino());
        rutaDto.setLongitudDestino(ruta.getLongitud_destino());
        rutaDto.setEs_definitiva(ruta.getEs_definitiva());
        rutaDto.setTiempo_estimado(ruta.getTiempo_estimado());
        rutaDto.setCosto_aproximado(ruta.getCosto_estimado());
        rutaDto.setCosto_real(ruta.getCosto_real());
        rutaDto.setTiempo_real(ruta.getTiempo_real());

        if (ruta.getTramos() != null) {
            rutaDto.setTramos(ruta.getTramos().stream().map(this::TramoToDto).collect(Collectors.toList()));
        }
        return rutaDto;
    }

    public CamionDto asignarDisponibilidad(Long id, Boolean disponibilidad) {
        Camion camion = camionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró un camión con el ID: " + id));
        boolean disponible = Boolean.TRUE.equals(disponibilidad);
        camion.setDisponibilidad(disponible);
        Camion guardado = camionRepository.save(camion);
        return CamionToDto(guardado);
    }

    public List<ContenedorDto> listarContenedoresActuales(Long id) {
        depositoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró un depósito con el ID: " + id));
        Set<Long> idsContenedores = getContenedoresEnDeposito(id);
        return idsContenedores.stream()
                .map(cid -> {
                    ContenedorDto dto = new ContenedorDto();
                    dto.setId_contenedor(cid);
                    return dto;
                })
                .toList();
    }

    public EstadoTramoDto crearEstadoTramo(EstadoTramoDto estadoTramoDto) {
        EstadoTramo nuevoEstado = new EstadoTramo();
        nuevoEstado.setNombre(estadoTramoDto.getNombre());
        nuevoEstado.setDescripcion(estadoTramoDto.getDescripcion());
        EstadoTramo guardado = estadoTramoRepository.save(nuevoEstado);
        return mapearEstadoTramoADto(guardado);
    }

    private EstadoTramoDto mapearEstadoTramoADto(EstadoTramo estado) {
        EstadoTramoDto dto = new EstadoTramoDto();
        dto.setId(estado.getId_estado_tramo());
        dto.setNombre(estado.getNombre());
        dto.setDescripcion(estado.getDescripcion());
        return dto;
    }
}
