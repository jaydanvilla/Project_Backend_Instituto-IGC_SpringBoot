package com.igc.backend.exception;

/**
 * Señala que una operación sobre el almacenamiento de archivos (p. ej. Supabase Storage)
 * no pudo completarse. Se traduce a una respuesta HTTP 502 en el manejador global.
 */
public class StorageOperationException extends RuntimeException {

    public StorageOperationException(String message) {
        super(message);
    }

    public StorageOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}
