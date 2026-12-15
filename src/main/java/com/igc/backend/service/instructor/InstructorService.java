package com.igc.backend.service.instructor;

import com.igc.backend.dto.request.InstructorRequest;
import com.igc.backend.dto.response.InstructorResponse;
import java.util.List;

public interface InstructorService {
    List<InstructorResponse> listarTodos();
    InstructorResponse obtenerPorId(Long id);
    InstructorResponse crear(InstructorRequest request);
    void eliminar(Long id);
    InstructorResponse actualizar(Long id, InstructorRequest request);
    InstructorResponse actualizarFoto(Long id, byte[] bytes, String originalFilename, String contentType);
}
