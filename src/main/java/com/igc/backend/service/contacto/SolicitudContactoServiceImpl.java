package com.igc.backend.service.contacto;

import com.igc.backend.dto.request.SolicitudContactoRequest;
import com.igc.backend.dto.response.SolicitudContactoResponse;
import com.igc.backend.exception.ResourceNotFoundException;
import com.igc.backend.model.SolicitudContacto;
import com.igc.backend.repository.SolicitudContactoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio de negocio para las solicitudes de contacto.
 *
 * <p>Al crear, deja el estado por defecto en "Pendiente"; el administrador lo cambia luego
 * mediante {@link #actualizarEstado(Long, String)}.</p>
 */
@Service
@RequiredArgsConstructor
public class SolicitudContactoServiceImpl implements SolicitudContactoService {

    private final SolicitudContactoRepository repository;

    @Override
    public List<SolicitudContactoResponse> listarTodas() {
        return repository.findAll().stream()
                .map(this::convertirAResponse)
                .collect(Collectors.toList());
    }

    @Override
    public SolicitudContactoResponse crear(SolicitudContactoRequest request) {
        SolicitudContacto entidad = new SolicitudContacto();
        entidad.setNombre(request.getNombre());
        entidad.setCorreo(request.getCorreo());
        entidad.setMensaje(request.getMensaje());
        // El estado por defecto es "Pendiente" gracias a la entidad

        SolicitudContacto guardado = repository.save(entidad);
        return convertirAResponse(guardado);
    }

    @Override
    public SolicitudContactoResponse actualizarEstado(Long id, String nuevoEstado) {
        // Solo se permiten los dos estados que maneja el panel de administración.
        // Se normaliza la capitalización para aceptar "pendiente"/"contactado".
        String estadoNormalizado = nuevoEstado == null ? "" : nuevoEstado.trim();
        if (!estadoNormalizado.equalsIgnoreCase("Pendiente")
                && !estadoNormalizado.equalsIgnoreCase("Contactado")) {
            throw new IllegalArgumentException("El estado debe ser 'Pendiente' o 'Contactado'.");
        }

        SolicitudContacto entidad = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Solicitud de contacto no encontrada con ID: " + id));

        entidad.setEstado(estadoNormalizado.equalsIgnoreCase("Pendiente") ? "Pendiente" : "Contactado");
        SolicitudContacto actualizado = repository.save(entidad);
        return convertirAResponse(actualizado);
    }

    @Override
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Solicitud de contacto no encontrada con ID: " + id);
        }
        repository.deleteById(id);
    }

    private SolicitudContactoResponse convertirAResponse(SolicitudContacto entidad) {
        return new SolicitudContactoResponse(
                entidad.getId(),
                entidad.getNombre(),
                entidad.getCorreo(),
                entidad.getMensaje(),
                entidad.getEstado(),
                entidad.getFechaRegistro()
        );
    }
}