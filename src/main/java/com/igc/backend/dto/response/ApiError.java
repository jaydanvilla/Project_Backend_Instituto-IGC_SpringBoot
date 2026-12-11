package com.igc.backend.dto.response;

import java.time.LocalDateTime;

/**
 * Estructura uniforme para todas las respuestas de error de la API.
 *
 * <p>Permite que el frontend (Angular) consuma siempre el mismo contrato:
 * fecha, código HTTP, título del error, mensaje legible y ruta que lo originó.</p>
 */
public record ApiError(
        LocalDateTime timestamp,
        int status,
        String error,
        String mensaje,
        String path
) {
}
