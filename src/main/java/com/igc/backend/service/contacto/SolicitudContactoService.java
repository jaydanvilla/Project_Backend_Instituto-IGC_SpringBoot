package com.igc.backend.service.contacto;

import com.igc.backend.dto.request.SolicitudContactoRequest;
import com.igc.backend.dto.response.SolicitudContactoResponse;
import java.util.List;

public interface SolicitudContactoService {
    List<SolicitudContactoResponse> listarTodas();
    SolicitudContactoResponse crear(SolicitudContactoRequest request);
    SolicitudContactoResponse actualizarEstado(Long id, String nuevoEstado);
    void eliminar(Long id);
}