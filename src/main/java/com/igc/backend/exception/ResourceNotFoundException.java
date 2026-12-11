package com.igc.backend.exception;

/**
 * Excepción de dominio utilizada cuando un recurso solicitado no existe en la base de datos.
 *
 * <p>Se lanza desde la capa de servicio para que el {@link GlobalExceptionHandler} la traduzca
 * a una respuesta HTTP 404 con un mensaje claro, en lugar de exponer excepciones genéricas.</p>
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
