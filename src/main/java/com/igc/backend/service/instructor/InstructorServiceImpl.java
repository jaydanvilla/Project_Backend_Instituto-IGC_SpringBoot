package com.igc.backend.service.instructor;

import com.igc.backend.dto.request.InstructorRequest;
import com.igc.backend.dto.response.InstructorResponse;
import com.igc.backend.exception.ResourceNotFoundException;
import com.igc.backend.model.Instructor;
import com.igc.backend.model.Modalidad;
import com.igc.backend.repository.InstructorRepository;
import com.igc.backend.repository.ModalidadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio de negocio para instructores.
 *
 * <p>Resuelve la modalidad antes de crear o actualizar para asegurar la integridad de la
 * llave foránea, y conserva la foto anterior cuando la actualización no envía una nueva.</p>
 */
@Service
@RequiredArgsConstructor
public class InstructorServiceImpl implements InstructorService {

    private final InstructorRepository repository;
    private final ModalidadRepository modalidadRepository;

    @Override
    public List<InstructorResponse> listarTodos() {
        return repository.findAll().stream()
                .map(this::convertirAResponse)
                .collect(Collectors.toList());
    }

    @Override
    public InstructorResponse obtenerPorId(Long id) {
        Instructor entidad = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Instructor no encontrado con ID: " + id));
        return convertirAResponse(entidad);
    }

    @Override
    public InstructorResponse crear(InstructorRequest request) {
        // Buscamos la modalidad para que no falle la llave foránea
        Modalidad modalidad = modalidadRepository.findById(request.getModalidadId())
                .orElseThrow(() -> new ResourceNotFoundException("Modalidad no encontrada con ID: " + request.getModalidadId()));

        Instructor entidad = new Instructor();
        entidad.setNombres(request.getNombres());
        entidad.setFotoUrl(request.getFotoUrl());
        entidad.setModalidad(modalidad);

        Instructor guardado = repository.save(entidad);
        return convertirAResponse(guardado);
    }

    @Override
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Instructor no encontrado con ID: " + id);
        }
        repository.deleteById(id);
    }

    private InstructorResponse convertirAResponse(Instructor entidad) {
        return new InstructorResponse(
                entidad.getId(),
                entidad.getNombres(),
                entidad.getFotoUrl(),
                entidad.getModalidad().getNombre(), // Extraemos el nombre de la modalidad
                entidad.getFechaCreacion()
        );
    }

    @Override
    public InstructorResponse actualizar(Long id, InstructorRequest request) {
        // 1. Buscamos al instructor que queremos actualizar
        Instructor entidad = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Instructor no encontrado con ID: " + id));

        // 2. Buscamos la nueva modalidad
        Modalidad modalidad = modalidadRepository.findById(request.getModalidadId())
                .orElseThrow(() -> new ResourceNotFoundException("Modalidad no encontrada con ID: " + request.getModalidadId()));

        // 3. Actualizamos los datos
        entidad.setNombres(request.getNombres());
        entidad.setModalidad(modalidad);

        // Si se envía una nueva foto, la actualizamos. Si no, conservamos la que ya tenía.
        if (request.getFotoUrl() != null && !request.getFotoUrl().isEmpty()) {
            entidad.setFotoUrl(request.getFotoUrl());
        }

        // 4. Guardamos y devolvemos la respuesta
        Instructor actualizado = repository.save(entidad);
        return convertirAResponse(actualizado);
    }

    @Override
    public InstructorResponse actualizarFoto(Long id, String fotoUrl) {
        Instructor entidad = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Instructor no encontrado con ID: " + id));

        entidad.setFotoUrl(fotoUrl);
        Instructor actualizado = repository.save(entidad);
        return convertirAResponse(actualizado);
    }

}