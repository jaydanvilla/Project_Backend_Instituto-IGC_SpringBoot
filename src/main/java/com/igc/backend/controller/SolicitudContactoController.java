package com.igc.backend.controller;

import com.igc.backend.dto.request.SolicitudContactoRequest;
import com.igc.backend.dto.response.SolicitudContactoResponse;
import com.igc.backend.service.contacto.SolicitudContactoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Endpoints para el formulario de contacto.
 *
 * <p>El POST es público para que cualquier visitante pueda escribir al instituto;
 * la lectura y la gestión de estados quedan reservadas al administrador autenticado.</p>
 */
@RestController
@RequestMapping("/api/contacto")
@RequiredArgsConstructor
public class SolicitudContactoController {

    private final SolicitudContactoService service;

    // GET PROTEGIDO (Solo el admin puede ver las solicitudes)
    @GetMapping
    public ResponseEntity<List<SolicitudContactoResponse>> listar() {
        return ResponseEntity.ok(service.listarTodas());
    }

    // POST PÚBLICO (Cualquiera en la web puede enviar sus datos)
    @PostMapping
    public ResponseEntity<SolicitudContactoResponse> crear(@Valid @RequestBody SolicitudContactoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    // PATCH PROTEGIDO (Para que el admin cambie el estado a "Contactado")
    @PatchMapping("/{id}/estado")
    public ResponseEntity<SolicitudContactoResponse> actualizarEstado(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {

        String nuevoEstado = body.get("estado");
        if (nuevoEstado == null || nuevoEstado.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo 'estado' es obligatorio");
        }

        return ResponseEntity.ok(service.actualizarEstado(id, nuevoEstado));
    }

    // DELETE PROTEGIDO
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}