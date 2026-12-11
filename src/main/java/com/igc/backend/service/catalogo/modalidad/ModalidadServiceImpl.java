package com.igc.backend.service.catalogo.modalidad;

import com.igc.backend.dto.request.ModalidadRequest;
import com.igc.backend.dto.response.ModalidadResponse;
import com.igc.backend.exception.ResourceNotFoundException;
import com.igc.backend.model.Modalidad;
import com.igc.backend.repository.ModalidadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio CRUD del catálogo de modalidades.
 */
@Service
@RequiredArgsConstructor
public class ModalidadServiceImpl implements ModalidadService {

    private final ModalidadRepository repository;

    @Override
    public List<ModalidadResponse> listarTodos() {
        return repository.findAll().stream()
                .map(this::convertirAResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ModalidadResponse obtenerPorId(Long id) {
        Modalidad entidad = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Modalidad no encontrada con ID: " + id));
        return convertirAResponse(entidad);
    }

    @Override
    public ModalidadResponse crear(ModalidadRequest request) {
        Modalidad entidad = new Modalidad();
        entidad.setNombre(request.getNombre());
        Modalidad guardado = repository.save(entidad);
        return convertirAResponse(guardado);
    }

    @Override
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Modalidad no encontrada con ID: " + id);
        }
        repository.deleteById(id);
    }

    private ModalidadResponse convertirAResponse(Modalidad entidad) {
        return new ModalidadResponse(
                entidad.getId(),
                entidad.getNombre(),
                entidad.getFechaCreacion(),
                entidad.getFechaActualizacion()
        );
    }
}