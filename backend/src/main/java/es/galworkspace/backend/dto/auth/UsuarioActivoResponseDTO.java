package es.galworkspace.backend.dto.auth;

import lombok.Builder;

@Builder
public record UsuarioActivoResponseDTO(
    Integer usuarioId,
    String username,
    String rol,
    Integer empleadoId,
    String nombreCompleto) {
}