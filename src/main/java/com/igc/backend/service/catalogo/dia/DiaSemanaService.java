package com.igc.backend.service.catalogo.dia;

import com.igc.backend.dto.request.DiaSemanaRequest;
import com.igc.backend.dto.response.DiaSemanaResponse;
import java.util.List;

public interface DiaSemanaService {
    List<DiaSemanaResponse> listarTodos();
    DiaSemanaResponse obtenerPorId(Long id);
    DiaSemanaResponse crear(DiaSemanaRequest request);
    void eliminar(Long id);
}