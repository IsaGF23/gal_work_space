package es.galworkspace.backend.dto.empleados;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;
import lombok.Builder;

@Builder
public record EmpleadoUpdateDTO(
    
    @NotBlank
    @Size(max = 250)
    String direccion,

    @NotNull
    @Pattern(regexp = "activo|baja|vacaciones")
    String estado,

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 8, fraction = 2)
    BigDecimal sueldo,

    @Size(max = 50)
    String foto,

    @NotNull
    Integer grupoDepartamento,

    @NotNull
    @Pattern(regexp = "admin|user")
    String rol,

    @NotBlank
    @Size(max = 20)
    String telefono,

    @NotBlank
    @Email
    @Size(max = 50)
    String emailContacto) {
}
