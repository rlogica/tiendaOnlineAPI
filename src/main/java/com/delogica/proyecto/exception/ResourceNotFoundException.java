package com.delogica.proyecto.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Excepción que se lanza cuando un recurso solicitado no se encuentra en la base de datos.
 * Al anotarla con @ResponseStatus, Spring Boot devolverá automáticamente un 404 NOT FOUND.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException { // Extiende RuntimeException para ser una excepción no verificada

    public ResourceNotFoundException(String message) {
        super(message);
    }
    
}
