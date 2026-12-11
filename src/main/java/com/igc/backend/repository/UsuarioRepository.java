package com.igc.backend.repository;

import com.igc.backend.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Acceso a datos de usuarios.
 *
 * <p>Spring Data JPA deriva la consulta a partir del nombre del método, por lo que
 * {@code findByUsername} equivale a {@code SELECT * FROM usuarios WHERE username = ?}.</p>
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsername(String username);
}