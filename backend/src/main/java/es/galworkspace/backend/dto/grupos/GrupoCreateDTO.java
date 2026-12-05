package es.galworkspace.backend.dto.grupos;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record GrupoCreateDTO(

    @NotBlank 
    @Size(max = 30) 
    String nombre, 
    
    List<Integer> empleados) {
}
