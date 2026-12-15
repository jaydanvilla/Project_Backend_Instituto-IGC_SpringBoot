package com.igc.backend.repository;

import com.igc.backend.model.Curso;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a datos de cursos.
 *
 * <p>Las relaciones de {@link Curso} son LAZY, por lo que los métodos que devuelven cursos
 * completos usan {@code @EntityGraph} para recuperar en una sola consulta el tipo, día,
 * ubicación, horarios e instructor. De esta forma el servicio puede construir el DTO sin
 * generar el problema N+1 ni una {@code LazyInitializationException}.</p>
 */
@Repository
public interface CursoRepository extends JpaRepository<Curso, Long> {

    @Override
    @EntityGraph(attributePaths = {"tipoCurso", "dia", "ubicacion", "horaInicio", "horaFin", "instructor", "instructor.modalidad"})
    List<Curso> findAll();

    @Override
    @EntityGraph(attributePaths = {"tipoCurso", "dia", "ubicacion", "horaInicio", "horaFin", "instructor", "instructor.modalidad"})
    Optional<Curso> findById(Long id);

    boolean existsByInstructorId(Long instructorId);
}
