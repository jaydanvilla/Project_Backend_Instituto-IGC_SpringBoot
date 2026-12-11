package com.igc.backend.service.catalogo.ubicacion;

import com.igc.backend.dto.request.UbicacionRequest;
import com.igc.backend.dto.response.UbicacionResponse;
import java.util.List;

public interface UbicacionService {
    List<UbicacionResponse> listarTodos();
    UbicacionResponse obtenerPorId(Long id);
    UbicacionResponse crear(UbicacionRequest request);
    void eliminar(Long id);
}