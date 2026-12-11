package com.igc.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Representación de salida de una modalidad.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ModalidadResponse {
    private Long id;
    private String nombre;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}