package es.galworkspace.backend.dto;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public final class Dtos {
    private Dtos() {
    }

    public record LoginDTO(@NotBlank String email_acceso, @NotBlank String password) {
    }

    public record LoginResponseDTO(String token, Integer usuarioId, String username, String rol, Integer empleadoId,
            String nombreCompleto) {
    }

    public record DestinatariosDTO(boolean paraGeneral, List<Integer> gruposDepartamento, List<Integer> empleados) {
    }

    public record ContenidoCreateDTO(@NotBlank @Size(max = 40) String titulo,
            @NotBlank @Size(max = 250) String descripcion, @NotNull String importancia,
            DestinatariosDTO destinatarios) {
    }

    public record ContenidoUpdateDTO(@NotBlank @Size(max = 40) String titulo,
            @NotBlank @Size(max = 250) String descripcion, @NotNull String importancia) {
    }

    public record MensajeResponseDTO(Integer id, String titulo, String descripcion, String importancia,
            Integer creadorId, String creador, String fechaCreacion, Boolean leido) {
    }

    public record TareaResponseDTO(Integer id, String titulo, String descripcion, String importancia, boolean estado,
            Integer creadorId, String creador, String fechaCreacion, Integer completadorId, String fechaCompletada) {
    }

    public record EventoCreateDTO(@Size(max = 40) String descripcion_fecha_evento, @NotNull OffsetDateTime fecha_limite,
            @NotBlank @Size(max = 250) String titulo, @NotBlank String descripcion, DestinatariosDTO destinatarios) {
    }

    public record EventoUpdateDTO(@Size(max = 40) String descripcion_fecha_evento, @NotNull OffsetDateTime fecha_limite,
            @NotBlank @Size(max = 250) String titulo, @NotBlank String descripcion) {
    }

    public record EventoResponseDTO(Integer id, String descripcionFechaEvento, OffsetDateTime fechaLimite,
            String titulo, String descripcion, Integer creadorId, String creador, String fechaCreacion) {
    }

    public record GrupoCreateDTO(@NotBlank @Size(max = 30) String nombre, @NotBlank @Size(max = 250) String descripcion,
            List<Integer> empleados) {
    }

    public record GrupoResponseDTO(Integer id, String nombre, String descripcion, String tipo,
            List<Integer> empleados) {
    }

    public record EmpleadoCreateDTO(@NotBlank @Size(max = 50) String nombre, @NotBlank @Size(max = 50) String apellido1,
            String apellido2, @NotBlank @Size(max = 9) String docIdentificacion,
            @NotBlank @Size(max = 250) String direccion, @NotNull LocalDate fechaAlta, @NotNull String estado,
            @NotNull @DecimalMin("0") java.math.BigDecimal sueldo, String foto, @NotNull @Min(1) @Max(8) Integer turno,
            @NotNull Integer grupoDepartamento, @NotNull String rol, @NotBlank String telefono,
            @NotBlank @Email String emailContacto) {
    }

    public record EmpleadoUpdateDTO(@NotBlank String nombre, @NotBlank String apellido1, String apellido2,
            @NotBlank String direccion, @NotNull LocalDate fechaAlta, @NotNull String estado,
            @NotNull @DecimalMin("0") java.math.BigDecimal sueldo, String foto, @NotNull @Min(1) @Max(8) Integer turno,
            @NotNull Integer grupoDepartamento, @NotNull String rol, String telefono,
            @NotBlank @Email String emailContacto) {
    }

    public record EstadoDTO(@NotNull String estado) {
    }

    public record EmpleadoResponseDTO(Integer id, Integer personaId, String nombre, String apellido1, String apellido2,
            String docIdentificacion, String direccion, LocalDate fechaAlta, String estado, java.math.BigDecimal sueldo,
            String foto, Integer usuarioId, String username, String emailAcceso, String rol, List<String> telefonos,
            List<String> emails, List<Integer> grupos) {
    }

    public record ContactoDTO(@NotBlank String valor) {
    }

    public record TelefonoResponseDTO(Integer id, Integer personaId, String numero) {
    }

    public record EmailResponseDTO(Integer id, Integer personaId, String email) {
    }
}
