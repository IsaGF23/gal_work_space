package es.galworkspace.backend.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepción personalizada que centraliza los errores de la API
 * Permite asociar error y codigo
 */
public class ApiException extends RuntimeException {
    
    private final HttpStatus status;

    public ApiException(HttpStatus estado, String msg) {
        super(msg);
        status = estado;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public static ApiException bad(String msg) {
        return new ApiException(HttpStatus.BAD_REQUEST, msg);
    }

    public static ApiException notFound(String msg) {
        return new ApiException(HttpStatus.NOT_FOUND, msg);
    }

    public static ApiException forbidden(String msg) {
        return new ApiException(HttpStatus.FORBIDDEN, msg);
    }

    public static ApiException conflict(String msg) {
        return new ApiException(HttpStatus.CONFLICT, msg);
    }

    public static ApiException unauthorized(String msg) {
        return new ApiException(HttpStatus.UNAUTHORIZED, msg);
    }
}
