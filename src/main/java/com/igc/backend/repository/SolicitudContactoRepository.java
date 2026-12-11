package com.igc.backend.repository;

import com.igc.backend.model.SolicitudContacto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos de las solicitudes de contacto.
 */
@Repository
public interface SolicitudContactoRepository extends JpaRepository<SolicitudContacto, Long> {
}