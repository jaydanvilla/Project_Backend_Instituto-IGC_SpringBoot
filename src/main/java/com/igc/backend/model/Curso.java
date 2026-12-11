package com.igc.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

/**
 * Entidad que representa un curso ofrecido por el instituto.
 *
 * <p>Concentra las relaciones con el catálogo (tipo, día, ubicación y horarios) y con el
 * instructor responsable. Se cargan en modo LAZY para no traer datos innecesarios en cada
 * consulta; cuando el servicio necesita armar el DTO, el repositorio las recupera en una
 * sola consulta mediante {@code @EntityGraph}.</p>
 */
@Entity
@Table(name = "cursos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "imagen_detalle_url", columnDefinition = "TEXT")
    private String imagenDetalleUrl;

    // --- Relaciones (Llaves Foráneas) ---
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tipo_curso_id", nullable = false)
    private TipoCurso tipoCurso;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dia_id", nullable = false)
    private DiaSemana dia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ubicacion_id", nullable = false)
    private Ubicacion ubicacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hora_inicio_id", nullable = false)
    private Horario horaInicio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hora_fin_id", nullable = false)
    private Horario horaFin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instructor_id", nullable = false)
    private Instructor instructor;

    // --- Auditoría ---
    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
        fechaActualizacion = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = LocalDateTime.now();
    }
}