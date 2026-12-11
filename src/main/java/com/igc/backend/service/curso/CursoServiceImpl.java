package com.igc.backend.service.curso;

import com.igc.backend.dto.request.CursoRequest;
import com.igc.backend.dto.response.CursoResponse;
import com.igc.backend.exception.ResourceNotFoundException;
import com.igc.backend.model.*;
import com.igc.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio de negocio para cursos.
 *
 * <p>Antes de guardar, resuelve cada entidad relacionada por su ID para garantizar que las
 * llaves foráneas existan y evitar errores de integridad en la base de datos. Convierte las
 * entidades a DTOs para no exponer el modelo de persistencia en la API.</p>
 */
@Service
@RequiredArgsConstructor
public class CursoServiceImpl implements CursoService {

    private final CursoRepository repository;
    private final TipoCursoRepository tipoCursoRepository;
    private final DiaSemanaRepository diaRepository;
    private final UbicacionRepository ubicacionRepository;
    private final HorarioRepository horarioRepository;
    private final InstructorRepository instructorRepository;

    @Override
    public List<CursoResponse> listarTodos() {
        return repository.findAll().stream()
                .map(this::convertirAResponse)
                .collect(Collectors.toList());
    }

    @Override
    public CursoResponse obtenerPorId(Long id) {
        Curso entidad = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Curso no encontrado con ID: " + id));
        return convertirAResponse(entidad);
    }

    @Override
    public CursoResponse crear(CursoRequest request) {
        Curso entidad = new Curso();
        mapearDatos(entidad, request);
        Curso guardado = repository.save(entidad);
        return convertirAResponse(guardado);
    }

    @Override
    public CursoResponse actualizar(Long id, CursoRequest request) {
        Curso entidad = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Curso no encontrado con ID: " + id));
        mapearDatos(entidad, request);
        Curso actualizado = repository.save(entidad);
        return convertirAResponse(actualizado);
    }

    @Override
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Curso no encontrado con ID: " + id);
        }
        repository.deleteById(id);
    }

    // Método auxiliar para no repetir código en crear y actualizar
    private void mapearDatos(Curso entidad, CursoRequest request) {
        entidad.setNombre(request.getNombre());
        entidad.setDescripcion(request.getDescripcion());
        entidad.setImagenDetalleUrl(request.getImagenDetalleUrl());

        // Buscamos cada entidad relacionada para que no falle la llave foránea
        TipoCurso tipo = tipoCursoRepository.findById(request.getTipoCursoId())
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de curso no encontrado"));
        DiaSemana dia = diaRepository.findById(request.getDiaId())
                .orElseThrow(() -> new ResourceNotFoundException("Día no encontrado"));
        Ubicacion ubicacion = ubicacionRepository.findById(request.getUbicacionId())
                .orElseThrow(() -> new ResourceNotFoundException("Ubicación no encontrada"));
        Horario hInicio = horarioRepository.findById(request.getHoraInicioId())
                .orElseThrow(() -> new ResourceNotFoundException("Hora de inicio no encontrada"));
        Horario hFin = horarioRepository.findById(request.getHoraFinId())
                .orElseThrow(() -> new ResourceNotFoundException("Hora de fin no encontrada"));

        // Validación de coherencia horaria: se comparan las horas reales del catálogo,
        // no los IDs, porque el orden de los IDs no garantiza el orden cronológico.
        if (!hFin.getHora().isAfter(hInicio.getHora())) {
            throw new IllegalArgumentException("La hora de fin debe ser posterior a la hora de inicio.");
        }

        Instructor instructor = instructorRepository.findById(request.getInstructorId())
                .orElseThrow(() -> new ResourceNotFoundException("Instructor no encontrado"));

        // Seteamos las relaciones
        entidad.setTipoCurso(tipo);
        entidad.setDia(dia);
        entidad.setUbicacion(ubicacion);
        entidad.setHoraInicio(hInicio);
        entidad.setHoraFin(hFin);
        entidad.setInstructor(instructor);
    }

    private CursoResponse convertirAResponse(Curso entidad) {
        return new CursoResponse(
                entidad.getId(),
                entidad.getNombre(),
                entidad.getDescripcion(),
                entidad.getImagenDetalleUrl(),
                entidad.getTipoCurso().getNombre(),
                entidad.getDia().getNombre(),
                entidad.getUbicacion().getNombre(),
                entidad.getHoraInicio().getHora().toString(),
                entidad.getHoraFin().getHora().toString(),
                entidad.getInstructor().getNombres(),
                entidad.getInstructor().getModalidad().getNombre(),
                entidad.getFechaCreacion()
        );
    }
}