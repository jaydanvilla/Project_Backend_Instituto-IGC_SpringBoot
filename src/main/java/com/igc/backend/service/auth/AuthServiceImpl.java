package com.igc.backend.service.auth;

import com.igc.backend.dto.request.LoginRequest;
import com.igc.backend.dto.response.LoginResponse;
import com.igc.backend.exception.ResourceNotFoundException;
import com.igc.backend.model.Usuario;
import com.igc.backend.repository.UsuarioRepository;
import com.igc.backend.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * Servicio de autenticación.
 *
 * <p>Delega la validación de credenciales en Spring Security y, si son correctas,
 * genera el JWT que el cliente usará en las rutas protegidas.</p>
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final JwtUtils jwtUtils;

    @Override
    public LoginResponse login(LoginRequest request) {
        // 1. Autenticamos usando Spring Security (Él buscará al usuario y validará la contraseña)
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        // 2. Si llega aquí, la contraseña es correcta. Obtenemos el usuario.
        Usuario usuario = usuarioRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        // 3. Generamos el Token JWT
        String token = jwtUtils.generateToken(usuario);

        // 4. Retornamos la respuesta
        return new LoginResponse(token, "Login exitoso");
    }
}