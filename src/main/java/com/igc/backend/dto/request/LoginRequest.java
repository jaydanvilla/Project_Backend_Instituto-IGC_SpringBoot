package com.igc.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Credenciales enviadas por el cliente para obtener un JWT.
 *
 * <p>Se validan como obligatorias para que el error de formato se responda como 400 antes
 * de intentar autenticar contra Spring Security.</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {

    @NotBlank(message = "El username es obligatorio")
    private String username;

    @NotBlank(message = "La contraseña es obligatoria")
    private String password;
}