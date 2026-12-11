package com.igc.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Representación de salida de un curso para el frontend.
 *
 * <p>Devuelve los nombres de las entidades relacionadas (no sus IDs) porque Angular solo
 * necesita mostrarlos en la ficha y en las tarjetas del catálogo.</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CursoResponse {
    private Long id;
    private String nombre;
    private String descripcion;
    private String imagenDetalleUrl;

    // Devolvemos los nombres para Angular
    private String tipoCurso;
    private String dia;
    private String ubicacion;
    private String horaInicio;
    private String horaFin;
    private String instructor;
    private String modalidad;

    private LocalDateTime fechaCreacion;
}