package es.galworkspace.backend.dto.contenidos;

import jakarta.validation.constraints.*;

public record ContenidoCreateDTO(
    @NotBlank @Size(max = 40) String titulo,
    @NotBlank @Size(max = 250) String descripcion, 
    @NotNull String importancia,
    DestinatariosDTO destinatarios) {
}