package com.igc.backend.exception;

import com.igc.backend.dto.response.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

/**
 * Punto único de traducción de excepciones a respuestas HTTP.
 *
 * <p>Cada manejador devuelve un contrato uniforme ({@link ApiError}) con un mensaje
 * comprensible para el usuario y sin filtrar detalles internos de implementación.
 * Los errores inesperados se registran en el log y se responden como 500.</p>
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 404 - El recurso solicitado no existe en la base de datos
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleResourceNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, "Recurso no encontrado", ex.getMessage(), request);
    }

    // 404 - La ruta solicitada no existe en la API
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> handleNoResourceFound(NoResourceFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, "Ruta no encontrada", "La ruta solicitada no existe en la API.", request);
    }

    // 401 - Credenciales inválidas o usuario no autenticado
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiError> handleAuthentication(AuthenticationException ex, HttpServletRequest request) {
        return build(HttpStatus.UNAUTHORIZED, "No autorizado", "Usuario o contraseña inválidos.", request);
    }

    // 403 - Usuario autenticado pero sin permisos suficientes
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        return build(HttpStatus.FORBIDDEN, "Acceso denegado", "No tiene permisos para realizar esta acción.", request);
    }

    // 400 - Errores de validación declarados con @Valid / @NotBlank / @NotNull / @Email
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String mensaje = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage() != null ? error.getDefaultMessage() : "Dato inválido")
                .collect(Collectors.joining("; "));
        return build(HttpStatus.BAD_REQUEST, "Datos inválidos", mensaje, request);
    }

    // 400 - Validaciones declaradas con @Validated en parametros/path (ConstraintViolation)
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {
        String mensaje = ex.getConstraintViolations().stream()
                .map(violation -> violation.getMessage() != null ? violation.getMessage() : "Dato inv?lido")
                .collect(Collectors.joining("; "));
        if (mensaje.isBlank()) {
            mensaje = "Los datos enviados no cumplen las validaciones requeridas.";
        }
        return build(HttpStatus.BAD_REQUEST, "Datos inv?lidos", mensaje, request);
    }

    // 400 - JSON mal formado, tipos de dato incorrectos o parámetros inválidos
    @ExceptionHandler({
            IllegalArgumentException.class,
            HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<ApiError> handleBadRequest(Exception ex, HttpServletRequest request) {
        String mensaje;
        if (ex instanceof IllegalArgumentException && ex.getMessage() != null) {
            mensaje = ex.getMessage();
        } else if (ex instanceof MethodArgumentTypeMismatchException tipoInvalido) {
            mensaje = "El valor '" + tipoInvalido.getValue() + "' no es válido para el parámetro '"
                    + tipoInvalido.getName() + "'.";
        } else if (ex instanceof MissingServletRequestParameterException faltante) {
            mensaje = "Falta el parámetro obligatorio '" + faltante.getParameterName() + "'.";
        } else {
            mensaje = "El cuerpo de la solicitud está mal formado o contiene datos inválidos.";
        }
        return build(HttpStatus.BAD_REQUEST, "Solicitud inválida", mensaje, request);
    }

    // 405 - El verbo HTTP no está permitido para esta ruta
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex,
                                                             HttpServletRequest request) {
        return build(HttpStatus.METHOD_NOT_ALLOWED, "Método no permitido",
                "El método HTTP '" + ex.getMethod() + "' no está soportado para esta ruta.", request);
    }

    // 415 - El Content-Type enviado no es compatible con el esperado por la API
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiError> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex,
                                                                HttpServletRequest request) {
        return build(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Tipo de contenido no soportado",
                "Use el encabezado 'Content-Type: application/json' para enviar la solicitud.", request);
    }

    // 413 - El archivo supera el tamaño máximo configurado para multipart
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiError> handleMaxUploadSize(MaxUploadSizeExceededException ex,
                                                        HttpServletRequest request) {
        return build(HttpStatus.PAYLOAD_TOO_LARGE, "Archivo demasiado grande",
                "El archivo supera el tamaño máximo permitido (5 MB).", request);
    }

    // 409 - Violación de integridad referencial (por ejemplo, borrar un curso con datos asociados)
    // 409 - Regla de negocio: operaci?n no permitida por el estado actual del recurso
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiError> handleIllegalState(IllegalStateException ex, HttpServletRequest request) {
        String mensaje = (ex.getMessage() != null && !ex.getMessage().isBlank())
                ? ex.getMessage()
                : "No se puede completar la operaci?n en el estado actual del recurso.";
        return build(HttpStatus.CONFLICT, "Conflicto de datos", mensaje, request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn("Conflicto de integridad de datos en {}: {}", request.getRequestURI(),
                ex.getMostSpecificCause().getMessage());
        return build(HttpStatus.CONFLICT, "Conflicto de datos",
                "No se puede completar la operación porque el registro está relacionado con otros datos.", request);
    }

    // 502 - Fallo al operar con el almacenamiento de archivos (Supabase Storage)
    @ExceptionHandler(StorageOperationException.class)
    public ResponseEntity<ApiError> handleStorageOperation(StorageOperationException ex,
                                                           HttpServletRequest request) {
        log.error("Error de almacenamiento en {}: {}", request.getRequestURI(), ex.getMessage(), ex);
        return build(HttpStatus.BAD_GATEWAY, "Error de almacenamiento",
                ex.getMessage() != null ? ex.getMessage() : "No se pudo completar la operación con el almacenamiento de archivos.",
                request);
    }
    // 500 - Cualquier error no controlado. Nunca se expone el detalle técnico al cliente
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneric(Exception ex, HttpServletRequest request) {
        log.error("Error interno no controlado en {}", request.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor",
                "Ocurrió un error interno en el servidor. Por favor, contacte a soporte.", request);
    }

    /**
     * Construye la respuesta de error con el contrato uniforme de la API.
     */
    private ResponseEntity<ApiError> build(HttpStatus status, String error, String mensaje,
                                           HttpServletRequest request) {
        ApiError body = new ApiError(
                LocalDateTime.now(),
                status.value(),
                error,
                mensaje,
                request.getRequestURI()
        );
        return ResponseEntity.status(status).body(body);
    }
}
