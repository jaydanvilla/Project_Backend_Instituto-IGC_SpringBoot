package com.igc.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Representación de salida de un horario del catálogo.
 *
 * <p>La hora se serializa como texto para que Angular la muestre directamente en los
 * formularios sin conversiones adicionales.</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HorarioResponse {
    private Long id;
    private String hora; // Devolvemos la hora como String para Angular
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}