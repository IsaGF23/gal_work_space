package es.galworkspace.backend.dto.contenidos;

import java.time.OffsetDateTime;
import jakarta.validation.constraints.*;
import lombok.Builder;

@Builder
public record EventoCreateDTO(
    
    @Size(max = 40) 
    String descripcion_fecha_evento, 

    @NotNull 
    OffsetDateTime fecha_limite,

    @NotBlank 
    @Size(max = 250) 
    String titulo,

    @NotBlank 
    String descripcion, 

    DestinatariosDTO destinatarios) {
}