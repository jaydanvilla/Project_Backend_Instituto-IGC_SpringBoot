package com.igc.backend.service.catalogo.tipo_curso;

import com.igc.backend.dto.request.TipoCursoRequest;
import com.igc.backend.dto.response.TipoCursoResponse;
import java.util.List;

public interface TipoCursoService {
    List<TipoCursoResponse> listarTodos();
    TipoCursoResponse crear(TipoCursoRequest request);

    TipoCursoResponse obtenerPorId(Long id);
    void eliminar(Long id);

}