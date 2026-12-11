package com.igc.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Datos de entrada para crear o actualizar un instructor.
 *
 * <p>La modalidad se envía por ID y el servicio la resuelve para garantizar que la llave
 * foránea exista. La foto es opcional para permitir altas sin imagen.</p>
 */
@Data
public class InstructorRequest {

    @NotBlank(message = "El nombre del instructor es obligatorio")
    private String nombres;

    private String fotoUrl; // Opcional al crear

    @NotNull(message = "La modalidad es obligatoria")
    private Long modalidadId;
}