package com.igc.backend.repository;

import com.igc.backend.model.DiaSemana;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos del catálogo de días de la semana.
 */
@Repository
public interface DiaSemanaRepository extends JpaRepository<DiaSemana, Long> {
}