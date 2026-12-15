package com.igc.backend.service.instructor;

import com.igc.backend.dto.request.InstructorRequest;
import com.igc.backend.dto.response.InstructorResponse;
import com.igc.backend.exception.ResourceNotFoundException;
import com.igc.backend.model.Instructor;
import com.igc.backend.model.Modalidad;
import com.igc.backend.repository.CursoRepository;
import com.igc.backend.repository.InstructorRepository;
import com.igc.backend.repository.ModalidadRepository;
import com.igc.backend.storage.SupabaseStorageClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio de negocio para instructores.
 *
 * <p>Resuelve la modalidad antes de crear o actualizar para asegurar la integridad de la
 * llave for?nea, y conserva la foto anterior cuando la actualizaci?n no env?a una nueva.
 * Las operaciones que tocan im?genes en Storage usan un enfoque estricto: si falla el
 * borrado de la imagen anterior, la operaci?n se detiene para no dejar residuos.</p>
 */
@Service
@RequiredArgsConstructor
public class InstructorServiceImpl implements InstructorService {

    private final InstructorRepository repository;
    private final ModalidadRepository modalidadRepository;
    private final CursoRepository cursoRepository;
    private final SupabaseStorageClient storageClient;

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
        // Buscamos la modalidad para que no falle la llave for?nea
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
        Instructor entidad = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Instructor no encontrado con ID: " + id));

        // 1. Verificar integridad: si tiene cursos asociados, no se toca la foto ni la BD.
        if (cursoRepository.existsByInstructorId(id)) {
            throw new IllegalStateException(
                    "No se puede eliminar el instructor porque tiene cursos asignados. Reas?gnalos primero.");
        }

        // 2. Estricto: solo si no tiene cursos, se elimina la foto del storage. Si falla, NO se borra el registro.
        String fotoUrl = entidad.getFotoUrl();
        if (fotoUrl != null && !fotoUrl.isBlank() && storageClient.belongsToConfiguredBucket(fotoUrl)) {
            storageClient.deleteByPublicUrl(fotoUrl);
        }

        // 3. Solo si el borrado en Storage fue exitoso (o no hab?a foto), se elimina el registro.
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

        // Si se env?a una nueva foto, la actualizamos. Si no, conservamos la que ya ten?a.
        if (request.getFotoUrl() != null && !request.getFotoUrl().isEmpty()) {
            entidad.setFotoUrl(request.getFotoUrl());
        }

        // 4. Guardamos y devolvemos la respuesta
        Instructor actualizado = repository.save(entidad);
        return convertirAResponse(actualizado);
    }

    @Override
    public InstructorResponse actualizarFoto(Long id, byte[] bytes, String originalFilename, String contentType) {
        Instructor entidad = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Instructor no encontrado con ID: " + id));

        // Estricto: si hay foto anterior en el bucket configurado, se borra PRIMERO.
        // Si el borrado falla, se lanza excepci?n y NO se sube la nueva foto ni se actualiza la BD.
        String fotoAnterior = entidad.getFotoUrl();
        if (fotoAnterior != null && !fotoAnterior.isBlank() && storageClient.belongsToConfiguredBucket(fotoAnterior)) {
            storageClient.deleteByPublicUrl(fotoAnterior);
        }

        // Solo si el borrado fue exitoso (o no hab?a foto anterior), se sube la nueva foto.
        String nuevaFotoUrl = storageClient.uploadFile(bytes, originalFilename, contentType);

        entidad.setFotoUrl(nuevaFotoUrl);
        Instructor actualizado = repository.save(entidad);
        return convertirAResponse(actualizado);
    }

}
