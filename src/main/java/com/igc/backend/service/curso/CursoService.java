package com.igc.backend.service.curso;

import com.igc.backend.dto.request.CursoRequest;
import com.igc.backend.dto.response.CursoResponse;
import java.util.List;

public interface CursoService {
    List<CursoResponse> listarTodos();
    CursoResponse obtenerPorId(Long id);
    CursoResponse crear(CursoRequest request);
    CursoResponse actualizar(Long id, CursoRequest request);
    void eliminar(Long id);
}