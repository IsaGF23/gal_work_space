package es.galworkspace.backend.dto.empleados;

public record EmailResponseDTO(
    Integer id, 
    Integer personaId, 
    String email) {
}