package es.galworkspace.backend.dto.empleados;

import java.time.LocalDate;
import java.util.List;

import lombok.Builder;

@Builder
public record EmpleadoResponseDTO(
        Integer id, 
        Integer personaId, 
        String nombre, 
        String apellido1, 
        String apellido2,
        String docIdentificacion, 
        String direccion, 
        LocalDate fechaAlta, 
        String estado, 
        java.math.BigDecimal sueldo,
        String foto, 
        Integer usuarioId, 
        String username, 
        String emailAcceso, 
        String rol, 
        List<String> telefonos,
        List<String> emails, 
        List<Integer> grupos) {
}