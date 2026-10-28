package es.galworkspace.backend.dto.contenidos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record MensajeCreateDTO(

    @NotBlank
    @Size(max = 40)
    String titulo,

    @NotBlank
    @Size(max = 250)
    String descripcion,

    @NotNull
    @Pattern(regexp = "urgente|importante|medio|bajo")
    String importancia,

    @NotNull
    @Valid
    DestinatariosDTO destinatarios

) {}