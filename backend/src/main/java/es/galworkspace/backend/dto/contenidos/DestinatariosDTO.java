package es.galworkspace.backend.dto.contenidos;

import java.util.List;
import lombok.Builder;

@Builder
public record DestinatariosDTO(
    boolean paraGeneral, 
    List<Integer> gruposDepartamento, 
    List<Integer> empleados) {
}