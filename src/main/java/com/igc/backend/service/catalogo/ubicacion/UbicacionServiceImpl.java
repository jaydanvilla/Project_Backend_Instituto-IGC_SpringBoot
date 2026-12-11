package com.igc.backend.service.catalogo.ubicacion;

import com.igc.backend.dto.request.UbicacionRequest;
import com.igc.backend.dto.response.UbicacionResponse;
import com.igc.backend.exception.ResourceNotFoundException;
import com.igc.backend.model.Ubicacion;
import com.igc.backend.repository.UbicacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio CRUD del catálogo de ubicaciones.
 */
@Service
@RequiredArgsConstructor
public class UbicacionServiceImpl implements UbicacionService {

    private final UbicacionRepository repository;

    @Override
    public List<UbicacionResponse> listarTodos() {
        return repository.findAll().stream()
                .map(this::convertirAResponse)
                .collect(Collectors.toList());
    }

    @Override
    public UbicacionResponse obtenerPorId(Long id) {
        Ubicacion entidad = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ubicación no encontrada con ID: " + id));
        return convertirAResponse(entidad);
    }

    @Override
    public UbicacionResponse crear(UbicacionRequest request) {
        Ubicacion entidad = new Ubicacion();
        entidad.setNombre(request.getNombre());
        Ubicacion guardado = repository.save(entidad);
        return convertirAResponse(guardado);
    }

    @Override
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Ubicación no encontrada con ID: " + id);
        }
        repository.deleteById(id);
    }

    private UbicacionResponse convertirAResponse(Ubicacion entidad) {
        return new UbicacionResponse(
                entidad.getId(),
                entidad.getNombre(),
                entidad.getFechaCreacion(),
                entidad.getFechaActualizacion()
        );
    }
}