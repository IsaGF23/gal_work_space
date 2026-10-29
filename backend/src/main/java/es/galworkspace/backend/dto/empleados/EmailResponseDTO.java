package es.galworkspace.backend.dto.empleados;

import lombok.Builder;

@Builder
public record EmailResponseDTO(
    Integer id, 
    Integer personaId, 
    String email) {
}