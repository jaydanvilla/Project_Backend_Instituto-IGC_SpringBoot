package com.igc.backend.repository;

import com.igc.backend.model.Instructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos de instructores.
 */
@Repository
public interface InstructorRepository extends JpaRepository<Instructor, Long> {
}