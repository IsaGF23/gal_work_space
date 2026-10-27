package es.galworkspace.backend.dto.empleados;

import jakarta.validation.constraints.*;

public record EstadoDTO(
    @NotNull
    @Pattern(regexp = "activo|baja|vacaciones")
    String estado) {
}