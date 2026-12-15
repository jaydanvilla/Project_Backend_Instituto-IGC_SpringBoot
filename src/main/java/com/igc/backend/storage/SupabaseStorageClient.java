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
 * Cliente m?nimo para subir archivos a Supabase Storage mediante su API REST.
 *
 * <p>Las claves secretas nuevas ({@code sb_secret_...}) no son un JWT. Supabase Storage
 * sigue exigiendo el encabezado {@code Authorization}; por eso se env?a el mismo valor
 * de {@code apikey} en ambos encabezados. Supabase permite expl?citamente esa
 * combinaci?n por compatibilidad. Enviar ?nicamente {@code apikey} provoca que Storage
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
     * Elimina del bucket configurado el objeto apuntado por una URL p?blica de Supabase.
     *
     * <p>Enfoque estricto: si la URL es nula/vac?a no hace nada; si no pertenece al bucket
     * configurado o si Supabase rechaza el borrado, lanza {@link com.igc.backend.exception.StorageOperationException}
     * para que la operaci?n de negocio se detenga y no queden inconsistencias.</p>
     */
    public void deleteByPublicUrl(String publicUrl) {
        if (publicUrl == null || publicUrl.isBlank()) {
            return;
        }

        String objectPath = extractObjectPath(publicUrl);
        URI deleteUri = buildUri("storage", "v1", "object", bucket, objectPath);

        HttpHeaders headers = new HttpHeaders();
        String apiKey = serviceRoleKey == null ? "" : serviceRoleKey.trim();
        headers.set("apikey", apiKey);
        headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey);

        try {
            restTemplate.exchange(deleteUri, HttpMethod.DELETE, new HttpEntity<Void>(headers), String.class);
            log.info("Imagen '{}' eliminada de Supabase Storage.", objectPath);
        } catch (HttpStatusCodeException ex) {
            log.error("Supabase Storage rechaz? el borrado de '{}': HTTP {} - {}",
                    objectPath, ex.getStatusCode().value(), ex.getResponseBodyAsString(), ex);
            throw new com.igc.backend.exception.StorageOperationException(
                    "No se pudo eliminar la imagen anterior del almacenamiento. Intenta de nuevo.", ex);
        } catch (RestClientException ex) {
            log.error("Error de comunicaci?n con Supabase Storage al borrar '{}'.", objectPath, ex);
            throw new com.igc.backend.exception.StorageOperationException(
                    "No se pudo eliminar la imagen anterior del almacenamiento. Intenta de nuevo.", ex);
        }
    }

    /**
     * Indica si la URL corresponde a un objeto del bucket configurado en este proyecto.
     */
    public boolean belongsToConfiguredBucket(String publicUrl) {
        if (publicUrl == null || publicUrl.isBlank()) {
            return false;
        }
        try {
            extractObjectPath(publicUrl);
            return true;
        } catch (com.igc.backend.exception.StorageOperationException ex) {
            return false;
        }
    }

    private String extractObjectPath(String publicUrl) {
        String baseUrl = supabaseUrl.endsWith("/")
                ? supabaseUrl.substring(0, supabaseUrl.length() - 1)
                : supabaseUrl;
        String prefix = baseUrl + "/storage/v1/object/public/" + bucket + "/";
        if (!publicUrl.startsWith(prefix)) {
            throw new com.igc.backend.exception.StorageOperationException(
                    "No se pudo identificar la imagen anterior en el almacenamiento configurado.");
        }
        String encodedPath = publicUrl.substring(prefix.length());
        if (encodedPath.isBlank()) {
            throw new com.igc.backend.exception.StorageOperationException(
                    "No se pudo identificar la imagen anterior en el almacenamiento configurado.");
        }
        // Decodifica cada segmento para reenviar la ruta correcta al endpoint de borrado.
        StringBuilder decoded = new StringBuilder();
        for (String segment : encodedPath.split("/")) {
            if (segment.isBlank()) {
                continue;
            }
            if (!decoded.isEmpty()) {
                decoded.append('/');
            }
            decoded.append(UriUtils.decode(segment, StandardCharsets.UTF_8));
        }
        if (decoded.isEmpty()) {
            throw new com.igc.backend.exception.StorageOperationException(
                    "No se pudo identificar la imagen anterior en el almacenamiento configurado.");
        }
        return decoded.toString();
    }

    /**
     * Sube un archivo al bucket configurado y devuelve su URL p?blica.
     *
     * @param bytes            contenido del archivo
     * @param originalFilename nombre original, usado como sufijo del nombre ?nico
     * @param contentType      tipo MIME del archivo (puede ser {@code null})
     * @return URL p?blica del objeto reci?n subido
     */
    public String uploadFile(byte[] bytes, String originalFilename, String contentType) {
        // Nombre ?nico para que no se sobrescriban fotos con el mismo nombre.
        String uniqueName = UUID.randomUUID() + "_" + safeFilename(originalFilename);

        URI uploadUri = buildUri("storage", "v1", "object", bucket, uniqueName);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(resolveContentType(contentType));

        // Clave sb_secret_...: Storage exige Authorization y el valor debe coincidir
        // exactamente con el de apikey. No es un JWT, pero esta combinaci?n es v?lida.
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
            log.error("Supabase Storage rechaz? la subida de '{}': HTTP {} - {}",
                    uniqueName, ex.getStatusCode().value(), ex.getResponseBodyAsString(), ex);
            throw new com.igc.backend.exception.StorageOperationException(
                    "No se pudo subir la imagen al almacenamiento. Intenta de nuevo.", ex);
        } catch (RestClientException ex) {
            log.error("Error de comunicaci?n con Supabase Storage al subir '{}'.", uniqueName, ex);
            throw new com.igc.backend.exception.StorageOperationException(
                    "No se pudo subir la imagen al almacenamiento. Intenta de nuevo.", ex);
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
     * Normaliza el tipo MIME recibido y usa uno seguro si viene vac?o o mal formado.
     */
    private MediaType resolveContentType(String contentType) {
        if (contentType == null || contentType.isBlank()) {
            return MediaType.parseMediaType(DEFAULT_CONTENT_TYPE);
        }
        try {
            return MediaType.parseMediaType(contentType);
        } catch (InvalidMediaTypeException ex) {
            log.warn("Content-Type no v?lido '{}'; se usar? {}.", contentType, DEFAULT_CONTENT_TYPE);
            return MediaType.parseMediaType(DEFAULT_CONTENT_TYPE);
        }
    }

    /**
     * Extrae ?nicamente el nombre del archivo, sin rutas de directorio.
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
