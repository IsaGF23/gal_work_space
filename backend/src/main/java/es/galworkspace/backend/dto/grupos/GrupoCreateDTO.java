package es.galworkspace.backend.dto.grupos;

import java.util.List;

import jakarta.validation.constraints.*;

public record GrupoCreateDTO(
    @NotBlank @Size(max = 30) String nombre, 
    List<Integer> empleados) {
}
