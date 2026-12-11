package com.igc.backend.service.catalogo.modalidad;

import com.igc.backend.dto.request.ModalidadRequest;
import com.igc.backend.dto.response.ModalidadResponse;
import java.util.List;

public interface ModalidadService {
    List<ModalidadResponse> listarTodos();
    ModalidadResponse obtenerPorId(Long id);
    ModalidadResponse crear(ModalidadRequest request);
    void eliminar(Long id);
}