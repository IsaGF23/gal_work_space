package es.galworkspace.backend.dto.empleados;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import lombok.Builder;

@Builder
public record EmpleadoCreateDTO(
    
    @NotBlank 
    @Size(max = 50) 
    String nombre, 

    @NotBlank 
    @Size(max = 50) 
    String apellido1,

    @Size(max = 50)
    String apellido2, 

    @NotBlank 
    @Size(max = 9) 
    String docIdentificacion,

    @NotBlank 
    @Size(max = 250) 
    String direccion, 

    @NotNull
    LocalDate fechaAlta, 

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
    @Min(1)
    @Max(8)
    Integer turno,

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
