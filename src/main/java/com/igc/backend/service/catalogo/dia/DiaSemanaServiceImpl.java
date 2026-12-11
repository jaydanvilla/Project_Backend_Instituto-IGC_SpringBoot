package com.igc.backend.service.catalogo.dia;

import com.igc.backend.dto.request.DiaSemanaRequest;
import com.igc.backend.dto.response.DiaSemanaResponse;
import com.igc.backend.exception.ResourceNotFoundException;
import com.igc.backend.model.DiaSemana;
import com.igc.backend.repository.DiaSemanaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio CRUD del catálogo de días de la semana.
 */
@Service
@RequiredArgsConstructor
public class DiaSemanaServiceImpl implements DiaSemanaService {

    private final DiaSemanaRepository repository;

    @Override
    public List<DiaSemanaResponse> listarTodos() {
        return repository.findAll().stream()
                .map(this::convertirAResponse)
                .collect(Collectors.toList());
    }

    @Override
    public DiaSemanaResponse obtenerPorId(Long id) {
        DiaSemana entidad = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Día de la semana no encontrado con ID: " + id));
        return convertirAResponse(entidad);
    }

    @Override
    public DiaSemanaResponse crear(DiaSemanaRequest request) {
        DiaSemana entidad = new DiaSemana();
        entidad.setNombre(request.getNombre());
        DiaSemana guardado = repository.save(entidad);
        return convertirAResponse(guardado);
    }

    @Override
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Día de la semana no encontrado con ID: " + id);
        }
        repository.deleteById(id);
    }

    private DiaSemanaResponse convertirAResponse(DiaSemana entidad) {
        return new DiaSemanaResponse(
                entidad.getId(),
                entidad.getNombre(),
                entidad.getFechaCreacion(),
                entidad.getFechaActualizacion()
        );
    }
}