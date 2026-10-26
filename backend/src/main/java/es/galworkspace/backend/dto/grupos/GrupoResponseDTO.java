package es.galworkspace.backend.dto.grupos;

import java.util.List;

public record GrupoResponseDTO(
    Integer id, 
    String refGrupo, 
    String nombre, 
    String tipo,
    List<Integer> empleados) {
}
