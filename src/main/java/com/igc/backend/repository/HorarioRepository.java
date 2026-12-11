package com.igc.backend.repository;

import com.igc.backend.model.Horario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos del catálogo de horarios.
 */
@Repository
public interface HorarioRepository extends JpaRepository<Horario, Long> {
}