package com.igc.backend.controller;

import com.igc.backend.dto.request.DiaSemanaRequest;
import com.igc.backend.dto.response.DiaSemanaResponse;
import com.igc.backend.service.catalogo.dia.DiaSemanaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints del catálogo de días de la semana.
 */
@RestController
@RequestMapping("/api/catalogo/dias")
@RequiredArgsConstructor
public class DiaSemanaController {

    private final DiaSemanaService service;

    @GetMapping
    public ResponseEntity<List<DiaSemanaResponse>> listar() {
        return ResponseEntity.ok(service.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DiaSemanaResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<DiaSemanaResponse> crear(@Valid @RequestBody DiaSemanaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}