package com.igc.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Configuración de CORS expuesta como un bean {@link CorsConfigurationSource}.
 *
 * <p>Se entrega como fuente de configuración (y no como {@code WebMvcConfigurer}) para que
 * Spring Security la use en su propia cadena de filtros. De esta forma se evita duplicar
 * cabeceras CORS y se garantiza que las peticiones preflight (OPTIONS) sean atendidas
 * antes de evaluar las reglas de autorización.</p>
 */
@Configuration
public class CorsConfig {

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Orígenes autorizados: Angular en local (incluido 127.0.0.1) y el frontend
        // desplegado en Netlify.
        configuration.setAllowedOrigins(List.of(
                "http://localhost:4200",
                "http://127.0.0.1:4200",
                "https://instituto-guayaquil-central.netlify.app"
        ));

        // PATCH es necesario para actualizar el estado de las solicitudes de contacto.
        configuration.setAllowedMethods(List.of(
                "GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"
        ));

        configuration.setAllowedHeaders(List.of("*"));
        // Permite enviar credenciales (por ejemplo, el header Authorization con el JWT).
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
