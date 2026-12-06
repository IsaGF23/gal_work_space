package es.galworkspace.backend.exception;

import es.galworkspace.backend.dto.errores.ErrorDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.OffsetDateTime;
import java.util.stream.Collectors;


/**
 * Esta clase gestiona las excepciones de la aplicación.
 * Devuelve respuestas JSON 
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ResponseEntity<ErrorDTO> body(HttpStatus status, String message, HttpServletRequest request) {

        ErrorDTO errorDTO = new ErrorDTO(
                OffsetDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI()
        );

        return ResponseEntity.status(status).body(errorDTO);
    }

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorDTO> api(ApiException e, HttpServletRequest request) {

        return body(e.getStatus(), e.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDTO> validation(MethodArgumentNotValidException e, HttpServletRequest request) {

        String message = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));

        return body(HttpStatus.BAD_REQUEST, message, request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorDTO> unreadable(HttpMessageNotReadableException e, HttpServletRequest request) {

        return body(
                HttpStatus.BAD_REQUEST,
                "El cuerpo debe ser un JSON válido.",
                request
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorDTO> data(DataIntegrityViolationException e, HttpServletRequest request) {

        return body(
                HttpStatus.CONFLICT,
                "La operación viola una restricción de integridad.",
                request
        );
    }

    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<ErrorDTO> manejarAccesoDenegado(AuthorizationDeniedException ex, HttpServletRequest request) {

        ErrorDTO error = ErrorDTO.builder()
                .timestamp(OffsetDateTime.now())
                .status(HttpStatus.FORBIDDEN.value())
                .error(HttpStatus.FORBIDDEN.getReasonPhrase())
                .message("No tienes permisos para realizar esta operación.")
                .path(request.getRequestURI())
                .build();

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDTO> other(Exception e, HttpServletRequest request) {

        log.error(
                "Error no controlado en {} {}",
                request.getMethod(),
                request.getRequestURI(),
                e
        );

        return body(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno del servidor.",
                request
        );
    }
}