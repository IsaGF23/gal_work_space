package es.galworkspace.backend.dto.auth;

import lombok.Builder;

@Builder
public record LoginResponseDTO(
    String token, 
    Integer usuarioId, 
    String username, 
    String rol, 
    Integer empleadoId,
    String nombreCompleto) {
}