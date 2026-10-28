package es.galworkspace.backend.dto.empleados;

import jakarta.validation.constraints.*;

public record ContactoDTO(

    @NotBlank 
    String valor) {
}