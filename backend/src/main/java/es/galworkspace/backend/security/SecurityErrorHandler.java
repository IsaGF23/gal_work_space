
package es.galworkspace.backend.security;

import es.galworkspace.backend.dto.errores.ErrorDTO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.OffsetDateTime;


/**
 * Gestiona los errores de autenticación y autorización de Spring Security.
 * Devuelve respuestas con un formato JSON estandarizado.
 */
@Component
@RequiredArgsConstructor
public class SecurityErrorHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception) throws IOException {

        writeError(
            response,
            HttpStatus.UNAUTHORIZED,
            "Autenticación requerida.",
            request.getRequestURI()
        );
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException exception) throws IOException {

        writeError(
            response,
            HttpStatus.FORBIDDEN,
            "No tienes permisos para realizar esta operación.",
            request.getRequestURI()
        );
    }

    private void writeError(
            HttpServletResponse response,
            HttpStatus status,
            String message,
            String path) throws IOException {

        ErrorDTO error = ErrorDTO.builder()
                .timestamp(OffsetDateTime.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .path(path)
                .build();

        response.setStatus(status.value());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        objectMapper.writeValue(response.getOutputStream(), error);
    }
}
