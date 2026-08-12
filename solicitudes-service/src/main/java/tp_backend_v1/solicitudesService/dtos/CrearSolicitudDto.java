package tp_backend_v1.solicitudesService.dtos;

import lombok.Data;

@Data
public class CrearSolicitudDto {
    private ClienteDto cliente;
    private ContenedorDto contenedor;
    private long fk_tarifa;
    private String latitudOrigen;
    private String longitudOrigen;
    private String latitudDestino;
    private String longitudDestino;

    public ClienteDto getDatosCliente() {
        ClienteDto clienteDto = new ClienteDto();
        clienteDto.setNombre(cliente.getNombre());
        clienteDto.setApellido(cliente.getApellido());
        clienteDto.setTelefono(cliente.getTelefono());
        clienteDto.setEmail(cliente.getEmail());
        return clienteDto;
    }

    public ContenedorDto getDatosContenedor() {
        // Importante: preservar el id_contenedor si vino en el request
        ContenedorDto contenedorDto = new ContenedorDto();
        contenedorDto.setId_contenedor(contenedor.getId_contenedor());
        contenedorDto.setPeso_kg(contenedor.getPeso_kg());
        contenedorDto.setVolumen_m3(contenedor.getVolumen_m3());
        // Si en el futuro se envían más campos en el request, se pueden mapear aquí
        return contenedorDto;
    }
}
