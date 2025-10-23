package com.delogica.proyecto.exception;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Clase centralizada para manejar excepciones en todos los controladores.
 * Captura excepciones específicas y formatea una respuesta JSON consistente usando el DTO ApiError.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Maneja la excepción cuando @Valid falla en un DTO de entrada.
     * Devuelve un 400 Bad Request con el código VALIDATION_ERROR y una lista de detalles.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, WebRequest request) {

        ApiError apiError = createApiError(HttpStatus.BAD_REQUEST, request);
        apiError.setCode("VALIDATION_ERROR");
        apiError.setMessage("Los datos enviados no superan la validación");

        // Extrae los detalles de cada campo que falló la validación
        List<ApiError.ValidationErrorDetail> validationErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> new ApiError.ValidationErrorDetail(
                        fieldError.getField(),
                        fieldError.getDefaultMessage()))
                .collect(Collectors.toList());

        apiError.setDetails(validationErrors);

        return new ResponseEntity<>(apiError, HttpStatus.BAD_REQUEST);
    }

    /**
     * Maneja la excepción para violaciones de reglas de negocio.
     * Devuelve un 409 Conflict con el código CONFLICT.
     */
    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ApiError> handleBusinessRuleException(
            BusinessRuleException ex, WebRequest request) {

        ApiError apiError = createApiError(HttpStatus.CONFLICT, request);
        apiError.setCode("BUSINESS_RULE_VIOLATION");
        apiError.setMessage(ex.getMessage());

        return new ResponseEntity<>(apiError, HttpStatus.CONFLICT);
    }

    /**
     * Maneja la excepción cuando un recurso no es encontrado.
     * Devuelve un 404 Not Found con el código RESOURCE_NOT_FOUND.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleResourceNotFoundException(
            ResourceNotFoundException ex, WebRequest request) {

        ApiError apiError = createApiError(HttpStatus.NOT_FOUND, request);
        apiError.setCode("RESOURCE_NOT_FOUND");
        apiError.setMessage(ex.getMessage());

        return new ResponseEntity<>(apiError, HttpStatus.NOT_FOUND);
    }
    
    /**
     * Maneja la excepción cuando el tipo de un parámetro del método es incorrecto.
     * Devuelve un 400 Bad Request con el código BAD_REQUEST.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleMethodArgumentTypeMismatch(
            MethodArgumentTypeMismatchException ex, WebRequest request) {

        ApiError apiError = createApiError(HttpStatus.BAD_REQUEST, request);
        apiError.setCode("BAD_REQUEST");
        String message = String.format("El parámetro '%s' con valor '%s' no es válido. Se esperaba un valor de tipo '%s'.",
                ex.getName(),
                ex.getValue(),
                Objects.requireNonNull(ex.getRequiredType()).getSimpleName());
        apiError.setMessage(message);
        
        return new ResponseEntity<>(apiError, HttpStatus.BAD_REQUEST);
    }

    /**
     * Método de utilidad para crear y poblar un objeto ApiError básico.
     */
    private ApiError createApiError(HttpStatus status, WebRequest request) {
        ApiError apiError = new ApiError();
        apiError.setTimestamp(LocalDateTime.now());
        apiError.setStatus(status.value());
        apiError.setError(status.getReasonPhrase());
        // Extrae la ruta de la petición actual
        if (request instanceof ServletWebRequest servletWebRequest) {
            apiError.setPath(servletWebRequest.getRequest().getRequestURI());
        }
        return apiError;
    }
}