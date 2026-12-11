package com.igc.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Datos de entrada para crear una hora en el catálogo.
 *
 * <p>La hora viaja como texto porque Angular la envía en formato {@code HH:mm} o
 * {@code HH:mm:ss}; el servicio la convierte a {@code LocalTime} y responde 400 si es inválida.</p>
 */
@Data
public class HorarioRequest {

    @NotBlank(message = "La hora es obligatoria (formato HH:mm o HH:mm:ss)")
    private String hora; // Recibimos un String desde Angular (ej. "19:00:00")
}