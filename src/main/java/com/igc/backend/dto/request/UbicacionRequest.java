package com.igc.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Datos de entrada para crear una ubicación en el catálogo.
 */
@Data
public class UbicacionRequest {

    @NotBlank(message = "El nombre de la ubicación es obligatorio")
    private String nombre;
}