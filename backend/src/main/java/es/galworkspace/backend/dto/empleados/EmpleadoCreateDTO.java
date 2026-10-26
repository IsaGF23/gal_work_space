package es.galworkspace.backend.dto.empleados;

import jakarta.validation.constraints.*;
import java.time.*;

public record EmpleadoCreateDTO(
    @NotBlank @Size(max = 50) String nombre, 
    @NotBlank @Size(max = 50) String apellido1,
    String apellido2, 
    @NotBlank @Size(max = 9) String docIdentificacion,
    @NotBlank @Size(max = 250) String direccion, 
    @NotNull LocalDate fechaAlta, 
    @NotNull String estado,
    @NotNull @DecimalMin("0") java.math.BigDecimal sueldo, 
    String foto, 
    @NotNull @Min(1) @Max(8) Integer turno,
    @NotNull Integer grupoDepartamento, 
    @NotNull String rol, 
    @NotBlank String telefono,
    @NotBlank @Email String emailContacto) {
}
