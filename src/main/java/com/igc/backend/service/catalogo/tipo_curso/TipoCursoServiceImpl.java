package com.igc.backend.service.catalogo.tipo_curso;

import com.igc.backend.dto.request.TipoCursoRequest;
import com.igc.backend.dto.response.TipoCursoResponse;
import com.igc.backend.exception.ResourceNotFoundException;
import com.igc.backend.model.TipoCurso;
import com.igc.backend.repository.TipoCursoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio CRUD del catálogo de tipos de curso.
 */
@Service
@RequiredArgsConstructor
public class TipoCursoServiceImpl implements TipoCursoService {

    private final TipoCursoRepository repository;

    @Override
    public List<TipoCursoResponse> listarTodos() {
        // Buscamos todas las entidades en la BD y las transformamos en DTOs
        return repository.findAll().stream()
                .map(this::convertirAResponse)
                .collect(Collectors.toList());
    }

    @Override
    public TipoCursoResponse crear(TipoCursoRequest request) {
        TipoCurso tipoCurso = new TipoCurso();
        tipoCurso.setNombre(request.getNombre());

        TipoCurso guardado = repository.save(tipoCurso);
        return convertirAResponse(guardado);
    }

    // Método auxiliar para mapear de Entidad a DTO
    private TipoCursoResponse convertirAResponse(TipoCurso entidad) {
        return new TipoCursoResponse(
                entidad.getId(),
                entidad.getNombre(),
                entidad.getFechaCreacion(),
                entidad.getFechaActualizacion()
        );
    }

    @Override
    public TipoCursoResponse obtenerPorId(Long id) {
        TipoCurso tipoCurso = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de curso no encontrado con ID: " + id));
        return convertirAResponse(tipoCurso);
    }

    @Override
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Tipo de curso no encontrado con ID: " + id);
        }
        repository.deleteById(id);
    }

}