package com.igc.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Datos de entrada para crear o actualizar un curso.
 *
 * <p>Recibe solo los identificadores de las entidades relacionadas (tipo, día, ubicación,
 * horarios e instructor) para que el servicio las resuelva y valide su existencia antes de
 * persistir, evitando exponer el modelo de base de datos en la API.</p>
 */
@Data
public class CursoRequest {

    @NotBlank(message = "El nombre del curso es obligatorio")
    private String nombre;

    private String descripcion;
    private String imagenDetalleUrl;

    @NotNull(message = "El tipo de curso es obligatorio")
    private Long tipoCursoId;

    @NotNull(message = "El día es obligatorio")
    private Long diaId;

    @NotNull(message = "La ubicación es obligatoria")
    private Long ubicacionId;

    @NotNull(message = "La hora de inicio es obligatoria")
    private Long horaInicioId;

    @NotNull(message = "La hora de fin es obligatoria")
    private Long horaFinId;

    @NotNull(message = "El instructor es obligatorio")
    private Long instructorId;
}