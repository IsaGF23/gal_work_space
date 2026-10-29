package es.galworkspace.backend.dto.empleados;

import jakarta.validation.constraints.*;
import lombok.Builder;

@Builder
public record EstadoDTO(
    
    @NotNull
    @Pattern(regexp = "activo|baja|vacaciones")
    String estado) {
}