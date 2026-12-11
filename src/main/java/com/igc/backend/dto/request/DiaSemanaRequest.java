package com.igc.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Datos de entrada para crear un día de la semana en el catálogo.
 */
@Data
public class DiaSemanaRequest {

    @NotBlank(message = "El nombre del día es obligatorio")
    private String nombre;
}