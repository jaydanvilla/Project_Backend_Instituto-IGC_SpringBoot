package com.igc.backend.storage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriUtils;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Cliente mínimo para subir archivos a Supabase Storage mediante su API REST.
 *
 * <p>Las claves secretas nuevas ({@code sb_secret_...}) no son un JWT. Supabase Storage
 * sigue exigiendo el encabezado {@code Authorization}; por eso se envía el mismo valor
 * de {@code apikey} en ambos encabezados. Supabase permite explícitamente esa
 * combinación por compatibilidad. Enviar únicamente {@code apikey} provoca que Storage
 * responda {@code headers must have required property 'authorization'}.</p>
 */
@Slf4j
@Component
public class SupabaseStorageClient {

    private static final String DEFAULT_CONTENT_TYPE = MediaType.APPLICATION_OCTET_STREAM_VALUE;

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${supabase.url}")
    private String supabaseUrl;

    @Value("${supabase.service-role-key}")
    private String serviceRoleKey;

    @Value("${supabase.bucket}")
    private String bucket;

    /**
     * Sube un archivo al bucket configurado y devuelve su URL pública.
     *
     * @param bytes            contenido del archivo
     * @param originalFilename nombre original, usado como sufijo del nombre único
     * @param contentType      tipo MIME del archivo (puede ser {@code null})
     * @return URL pública del objeto recién subido
     */
    public String uploadFile(byte[] bytes, String originalFilename, String contentType) {
        // Nombre único para que no se sobrescriban fotos con el mismo nombre.
        String uniqueName = UUID.randomUUID() + "_" + safeFilename(originalFilename);

        URI uploadUri = buildUri("storage", "v1", "object", bucket, uniqueName);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(resolveContentType(contentType));

        // Clave sb_secret_...: Storage exige Authorization y el valor debe coincidir
        // exactamente con el de apikey. No es un JWT, pero esta combinación es válida.
        String apiKey = serviceRoleKey == null ? "" : serviceRoleKey.trim();
        headers.set("apikey", apiKey);
        headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey);

        HttpEntity<byte[]> request = new HttpEntity<>(bytes, headers);

        try {
            ResponseEntity<String> response =
                    restTemplate.exchange(uploadUri, HttpMethod.POST, request, String.class);
            log.debug("Imagen '{}' subida a Supabase Storage (HTTP {}).",
                    uniqueName, response.getStatusCode().value());
        } catch (HttpStatusCodeException ex) {
            // Registra el estado y el cuerpo real devuelto por Supabase para diagnosticar.
            log.error("Supabase Storage rechazó la subida de '{}': HTTP {} - {}",
                    uniqueName, ex.getStatusCode().value(), ex.getResponseBodyAsString(), ex);
            throw new RuntimeException("No se pudo subir la imagen a Supabase Storage (HTTP "
                    + ex.getStatusCode().value() + "): " + ex.getResponseBodyAsString(), ex);
        } catch (RestClientException ex) {
            log.error("Error de comunicación con Supabase Storage al subir '{}'.", uniqueName, ex);
            throw new RuntimeException("No se pudo conectar con Supabase Storage.", ex);
        }

        return buildUri("storage", "v1", "object", "public", bucket, uniqueName).toString();
    }

    /**
     * Construye una URI codificando cada segmento por separado, para que nombres con
     * espacios, acentos o barras no rompan la ruta del objeto.
     */
    private URI buildUri(String... segments) {
        String baseUrl = supabaseUrl.endsWith("/")
                ? supabaseUrl.substring(0, supabaseUrl.length() - 1)
                : supabaseUrl;
        StringBuilder uri = new StringBuilder(baseUrl);
        for (String segment : segments) {
            uri.append('/').append(UriUtils.encodePathSegment(segment, StandardCharsets.UTF_8));
        }
        return URI.create(uri.toString());
    }

    /**
     * Normaliza el tipo MIME recibido y usa uno seguro si viene vacío o mal formado.
     */
    private MediaType resolveContentType(String contentType) {
        if (contentType == null || contentType.isBlank()) {
            return MediaType.parseMediaType(DEFAULT_CONTENT_TYPE);
        }
        try {
            return MediaType.parseMediaType(contentType);
        } catch (InvalidMediaTypeException ex) {
            log.warn("Content-Type no válido '{}'; se usará {}.", contentType, DEFAULT_CONTENT_TYPE);
            return MediaType.parseMediaType(DEFAULT_CONTENT_TYPE);
        }
    }

    /**
     * Extrae únicamente el nombre del archivo, sin rutas de directorio.
     */
    private String safeFilename(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            return "archivo";
        }
        String name = originalFilename.replace('\\', '/');
        int slash = name.lastIndexOf('/');
        if (slash >= 0) {
            name = name.substring(slash + 1);
        }
        name = name.trim();
        return name.isBlank() ? "archivo" : name;
    }
}
