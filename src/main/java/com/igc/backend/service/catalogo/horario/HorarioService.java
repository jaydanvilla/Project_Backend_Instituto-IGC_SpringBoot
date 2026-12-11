package com.igc.backend.service.catalogo.horario;

import com.igc.backend.dto.request.HorarioRequest;
import com.igc.backend.dto.response.HorarioResponse;
import java.util.List;

public interface HorarioService {
    List<HorarioResponse> listarTodos();
    HorarioResponse obtenerPorId(Long id);
    HorarioResponse crear(HorarioRequest request);
    void eliminar(Long id);
}