package com.igc.backend.service.catalogo.horario;

import com.igc.backend.dto.request.HorarioRequest;
import com.igc.backend.dto.response.HorarioResponse;
import com.igc.backend.exception.ResourceNotFoundException;
import com.igc.backend.model.Horario;
import com.igc.backend.repository.HorarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio CRUD del catálogo de horarios.
 *
 * <p>Convierte el texto recibido desde Angular a {@link LocalTime}, aceptando tanto
 * {@code HH:mm} como {@code HH:mm:ss}; si el formato es inválido responde 400.</p>
 */
@Service
@RequiredArgsConstructor
public class HorarioServiceImpl implements HorarioService {

    private final HorarioRepository repository;

    @Override
    public List<HorarioResponse> listarTodos() {
        return repository.findAll().stream()
                .map(this::convertirAResponse)
                .collect(Collectors.toList());
    }

    @Override
    public HorarioResponse obtenerPorId(Long id) {
        Horario entidad = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Horario no encontrado con ID: " + id));
        return convertirAResponse(entidad);
    }

    @Override
    public HorarioResponse crear(HorarioRequest request) {
        Horario entidad = new Horario();

        // Convertimos el String que viene de Angular a LocalTime de Java
        // Usamos un formateador por si envían "19:00" o "19:00:00"
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm[:ss]");
            entidad.setHora(LocalTime.parse(request.getHora(), formatter));
        } catch (Exception e) {
            throw new IllegalArgumentException("Formato de hora inválido. Use HH:mm o HH:mm:ss");
        }

        Horario guardado = repository.save(entidad);
        return convertirAResponse(guardado);
    }

    @Override
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Horario no encontrado con ID: " + id);
        }
        repository.deleteById(id);
    }

    private HorarioResponse convertirAResponse(Horario entidad) {
        return new HorarioResponse(
                entidad.getId(),
                entidad.getHora().toString(), // Convertimos el LocalTime a String
                entidad.getFechaCreacion(),
                entidad.getFechaActualizacion()
        );
    }
}