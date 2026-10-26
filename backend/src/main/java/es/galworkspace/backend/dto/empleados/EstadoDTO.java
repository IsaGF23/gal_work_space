package es.galworkspace.backend.dto.empleados;

import jakarta.validation.constraints.*;

public record EstadoDTO(
    @NotNull String estado) {
}