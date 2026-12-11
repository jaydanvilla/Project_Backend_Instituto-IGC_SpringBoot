package com.igc.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Datos que envía un visitante desde el formulario de contacto.
 *
 * <p>El estado no se recibe desde el cliente: el servicio lo inicializa como "Pendiente"
 * para que solo el administrador pueda cambiarlo después.</p>
 */
@Data
public class SolicitudContactoRequest {

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Debe ser un correo electrónico válido")
    private String correo;

    private String mensaje; // Opcional
}