package com.igc.backend.repository;

import com.igc.backend.model.TipoCurso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos del catálogo de tipos de curso.
 */
@Repository
public interface TipoCursoRepository extends JpaRepository<TipoCurso, Long> {
}