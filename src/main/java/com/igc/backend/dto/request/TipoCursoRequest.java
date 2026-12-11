package com.igc.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Datos de entrada para crear un tipo de curso en el catálogo.
 */
@Data
public class TipoCursoRequest {

    @NotBlank(message = "El nombre del tipo de curso es obligatorio")
    private String nombre;
}