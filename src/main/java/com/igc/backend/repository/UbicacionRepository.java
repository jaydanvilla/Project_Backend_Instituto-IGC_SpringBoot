package com.igc.backend.repository;

import com.igc.backend.model.Ubicacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos del catálogo de ubicaciones.
 */
@Repository
public interface UbicacionRepository extends JpaRepository<Ubicacion, Long> {
}