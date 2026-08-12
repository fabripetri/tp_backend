package tp_backend_v1.trasladoService.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Excepción que se lanza cuando no se encuentra un recurso solicitado.
 * Al anotarla con @ResponseStatus(HttpStatus.NOT_FOUND), cualquier controlador
 * que no capture esta excepción hará que Spring devuelva automáticamente una
 * respuesta HTTP 404 Not Found.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
