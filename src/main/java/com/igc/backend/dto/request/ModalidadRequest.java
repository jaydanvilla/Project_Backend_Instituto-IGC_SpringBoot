package com.igc.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Datos de entrada para crear una modalidad en el catálogo.
 */
@Data
public class ModalidadRequest {

    @NotBlank(message = "El nombre de la modalidad es obligatorio")
    private String nombre;
}