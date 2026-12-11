package com.igc.backend.controller;

import com.igc.backend.dto.request.TipoCursoRequest;
import com.igc.backend.dto.response.TipoCursoResponse;
import com.igc.backend.service.catalogo.tipo_curso.TipoCursoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints del catálogo de tipos de curso.
 *
 * <p>Lectura pública para poblar los selectores del frontend; escritura protegida con JWT.</p>
 */
@RestController
@RequestMapping("/api/catalogo/tipos-curso")
@RequiredArgsConstructor
public class TipoCursoController {

    private final TipoCursoService service;

    @GetMapping
    public ResponseEntity<List<TipoCursoResponse>> listar() {
        return ResponseEntity.ok(service.listarTodos());
    }

    @PostMapping
    public ResponseEntity<TipoCursoResponse> crear(@Valid @RequestBody TipoCursoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TipoCursoResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build(); // Devuelve un 204 No Content (borrado exitoso)
    }

}