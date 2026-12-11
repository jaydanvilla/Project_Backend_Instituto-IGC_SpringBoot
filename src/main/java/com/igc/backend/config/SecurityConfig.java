package com.igc.backend.config;

import com.igc.backend.security.CustomUserDetailsService;
import com.igc.backend.security.JwtAuthenticationFilter;
import com.igc.backend.security.JwtUtils;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

/**
 * Configuración central de seguridad de la API.
 *
 * <p>La API es stateless: no se crean sesiones HTTP, toda la identidad viaja en el JWT.
 * Se definen aquí las reglas de autorización por verbo HTTP, la integración con CORS,
 * el manejo de errores 401/403 en formato JSON y el filtro que valida el token.</p>
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtUtils jwtUtils;
    private final CustomUserDetailsService customUserDetailsService;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, CorsConfigurationSource corsConfigurationSource)
            throws Exception {

        // Se construye el filtro como instancia local (no como @Component) para evitar que
        // Spring Boot lo registre dos veces: una en el contenedor de servlets y otra en
        // la cadena de seguridad. Así solo se ejecuta donde corresponde.
        JwtAuthenticationFilter jwtAuthFilter =
                new JwtAuthenticationFilter(jwtUtils, customUserDetailsService);

        http
                // API stateless basada en JWT: CSRF no aplica.
                .csrf(AbstractHttpConfigurer::disable)
                // Se integra CORS con la cadena de seguridad para que los preflight (OPTIONS)
                // no sean rechazados antes de llegar al controlador.
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                // Respuestas JSON coherentes cuando Spring Security rechaza una petición.
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"status\":401,\"error\":\"No autorizado\","
                                    + "\"mensaje\":\"Debe iniciar sesión para acceder a este recurso\"}");
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"status\":403,\"error\":\"Acceso denegado\","
                                    + "\"mensaje\":\"No tiene permisos para realizar esta acción\"}");
                        })
                )
                .authorizeHttpRequests(auth -> auth
                        // 1. Swagger / OpenAPI es público para poder documentar y probar la API.
                        .requestMatchers(
                                "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**",
                                "/v3/api-docs", "/api-docs/**", "/api-docs",
                                "/swagger-resources/**", "/webjars/**", "/error"
                        ).permitAll()

                        // 2. Login público: es el punto de entrada para obtener el token.
                        .requestMatchers("/api/auth/**").permitAll()

                        // 3. Lectura pública (GET) para que el frontend muestre cursos,
                        //    instructores y catálogos sin exigir autenticación.
                        .requestMatchers(HttpMethod.GET,
                                "/api/cursos/**", "/api/instructores/**", "/api/catalogo/**").permitAll()

                        // 4. Escritura protegida: solo un usuario con rol ADMIN puede modificar
                        //    cursos, instructores y catálogos.
                        .requestMatchers(HttpMethod.POST,
                                "/api/cursos/**", "/api/instructores/**", "/api/catalogo/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT,
                                "/api/cursos/**", "/api/instructores/**", "/api/catalogo/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE,
                                "/api/cursos/**", "/api/instructores/**", "/api/catalogo/**").hasRole("ADMIN")

                        // 5. Contacto: el visitante puede enviar el formulario (POST),
                        //    pero solo el administrador puede leerlo, actualizarlo o borrarlo.
                        .requestMatchers(HttpMethod.POST, "/api/contacto/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/contacto/**").authenticated()
                        .requestMatchers(HttpMethod.PATCH, "/api/contacto/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/contacto/**").hasRole("ADMIN")

                        // 6. Cualquier otra ruta requiere autenticación.
                        .anyRequest().authenticated()
                )
                .sessionManagement(sess -> sess
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Codificador de contraseñas. BCrypt aplica sal aleatoria y es el estándar recomendado.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Provider que delega la búsqueda del usuario en {@link CustomUserDetailsService}
     * y valida la contraseña con el codificador anterior.
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(customUserDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    /**
     * Expone el AuthenticationManager que utiliza el servicio de login.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
