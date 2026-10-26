package es.galworkspace.backend.dto.empleados;

import jakarta.validation.constraints.*;

public record EmpleadoUpdateDTO(
    @NotBlank @Size(max = 250) String direccion, 
    @NotNull String estado,
        @NotNull @DecimalMin("0") java.math.BigDecimal sueldo, 
        @Size(max = 50) String foto,
        @NotNull Integer grupoDepartamento, 
        @NotNull String rol,
        @NotBlank String telefono,
        @NotBlank @Email String emailContacto) {
}
