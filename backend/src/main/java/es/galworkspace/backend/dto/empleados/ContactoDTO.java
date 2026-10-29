package es.galworkspace.backend.dto.empleados;

import jakarta.validation.constraints.*;
import lombok.Builder;

@Builder
public record ContactoDTO(

    @NotBlank 
    String valor) {
}