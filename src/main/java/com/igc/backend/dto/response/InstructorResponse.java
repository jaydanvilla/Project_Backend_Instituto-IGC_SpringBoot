package com.igc.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Representación de salida de un instructor para el frontend.
 *
 * <p>Expone el nombre de la modalidad en lugar de su ID para que el cliente no tenga que
 * resolver catálogos adicionales.</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InstructorResponse {
    private Long id;
    private String nombres;
    private String fotoUrl;
    private String modalidadNombre; // Devolvemos el nombre, no el ID
    private LocalDateTime fechaCreacion;
}