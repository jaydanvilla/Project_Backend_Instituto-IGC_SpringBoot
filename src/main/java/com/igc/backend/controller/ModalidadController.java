package com.igc.backend.controller;

import com.igc.backend.dto.request.ModalidadRequest;
import com.igc.backend.dto.response.ModalidadResponse;
import com.igc.backend.service.catalogo.modalidad.ModalidadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints del catálogo de modalidades.
 */
@RestController
@RequestMapping("/api/catalogo/modalidades")
@RequiredArgsConstructor
public class ModalidadController {

    private final ModalidadService service;

    @GetMapping
    public ResponseEntity<List<ModalidadResponse>> listar() {
        return ResponseEntity.ok(service.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ModalidadResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<ModalidadResponse> crear(@Valid @RequestBody ModalidadRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}