package es.galworkspace.backend.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.OffsetDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ResponseEntity<?> body(HttpStatus s, String m, HttpServletRequest r) {
        return ResponseEntity.status(s)
                .body(new ErrorDTO(OffsetDateTime.now(), s.value(), s.getReasonPhrase(), m, r.getRequestURI()));
    }

    record ErrorDTO(OffsetDateTime timestamp, int status, String error, String message, String path) {
    }

    @ExceptionHandler(ApiException.class)
    ResponseEntity<?> api(ApiException e, HttpServletRequest r) {
        return body(e.getStatus(), e.getMessage(), r);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<?> validation(MethodArgumentNotValidException e, HttpServletRequest r) {
        return body(HttpStatus.BAD_REQUEST, e.getBindingResult().getFieldErrors().stream()
                .map(x -> x.getField() + ": " + x.getDefaultMessage()).collect(Collectors.joining(", ")), r);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<?> unreadable(HttpMessageNotReadableException e, HttpServletRequest r) {
        return body(HttpStatus.BAD_REQUEST, "El cuerpo debe ser un JSON válido.", r);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<?> data(DataIntegrityViolationException e, HttpServletRequest r) {
        return body(HttpStatus.CONFLICT, "La operación viola una restricción de integridad.", r);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<?> other(Exception e, HttpServletRequest r) {
        log.error("Error no controlado en {} {}", r.getMethod(), r.getRequestURI(), e);
        return body(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor.", r);
    }
}
