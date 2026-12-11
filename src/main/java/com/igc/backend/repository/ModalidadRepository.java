package com.igc.backend.repository;

import com.igc.backend.model.Modalidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos del catálogo de modalidades.
 */
@Repository
public interface ModalidadRepository extends JpaRepository<Modalidad, Long> {
}