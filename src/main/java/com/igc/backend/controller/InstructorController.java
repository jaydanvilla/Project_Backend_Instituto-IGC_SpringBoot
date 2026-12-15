package com.igc.backend.controller;

import com.igc.backend.dto.request.InstructorRequest;
import com.igc.backend.dto.response.InstructorResponse;
import com.igc.backend.service.instructor.InstructorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Endpoints REST para la gesti?n de instructores.
 *
 * <p>La lectura es p?blica y la escritura est? protegida con JWT.</p>
 */
@RestController
@RequestMapping("/api/instructores")
@RequiredArgsConstructor
public class InstructorController {

    private final InstructorService service;

    @GetMapping
    public ResponseEntity<List<InstructorResponse>> listar() {
        return ResponseEntity.ok(service.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<InstructorResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<InstructorResponse> crear(@Valid @RequestBody InstructorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<InstructorResponse> actualizar(@PathVariable Long id, @Valid @RequestBody InstructorRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @PostMapping(value = "/{id}/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<InstructorResponse> subirFoto(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) throws java.io.IOException {

        return ResponseEntity.ok(service.actualizarFoto(
                id, file.getBytes(), file.getOriginalFilename(), file.getContentType()));
    }

    @PutMapping(value = "/{id}/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<InstructorResponse> actualizarFoto(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) throws java.io.IOException {

        return ResponseEntity.ok(service.actualizarFoto(
                id, file.getBytes(), file.getOriginalFilename(), file.getContentType()));
    }

}
