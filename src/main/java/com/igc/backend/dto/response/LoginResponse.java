package com.igc.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Respuesta del login: contiene el JWT y un mensaje informativo.
 *
 * <p>El frontend guarda el token y lo envía en el header {@code Authorization} para
 * acceder a las rutas protegidas.</p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse {
    private String token;
    private String mensaje;
}