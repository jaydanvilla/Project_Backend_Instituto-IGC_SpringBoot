package com.igc.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Representación de salida de una ubicación.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UbicacionResponse {
    private Long id;
    private String nombre;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}