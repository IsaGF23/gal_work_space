package es.galworkspace.backend.dto.errores;

import java.time.OffsetDateTime;
import lombok.Builder;

@Builder
public record ErrorDTO(
    OffsetDateTime timestamp,
    int status,
    String error,
    String message,
    String path) {
}