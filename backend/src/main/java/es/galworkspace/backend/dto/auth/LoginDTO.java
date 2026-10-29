package es.galworkspace.backend.dto.auth;

import jakarta.validation.constraints.*;
import lombok.Builder;

@Builder
public record LoginDTO(

    @NotBlank 
    String email_acceso,

    @NotBlank
    String password) {
}