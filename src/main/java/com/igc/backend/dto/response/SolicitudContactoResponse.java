package com.igc.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Representación de salida de una solicitud de contacto.
 *
 * <p>Incluye el estado y la fecha de registro para que el panel de administración pueda
 * listar y dar seguimiento a los mensajes recibidos.</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SolicitudContactoResponse {
    private Long id;
    private String nombre;
    private String correo;
    private String mensaje;
    private String estado;
    private LocalDateTime fechaRegistro;
}