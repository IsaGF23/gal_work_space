
package es.galworkspace.backend.mapper;

import java.util.List;
import org.springframework.stereotype.Component;

import es.galworkspace.backend.dto.empleados.EmpleadoCreateDTO;
import es.galworkspace.backend.dto.empleados.EmpleadoResponseDTO;
import es.galworkspace.backend.model.Empleado;
import es.galworkspace.backend.model.EstadoEmpleado;
import es.galworkspace.backend.model.Persona;

@Component
public class EmpleadoMapper {

    public EmpleadoResponseDTO toDTO(
            Empleado empleado,
            Integer usuarioId,
            String username,
            String emailAcceso,
            String rol,
            List<String> telefonos,
            List<String> emails,
            List<Integer> grupos) {

        if (empleado == null) {
            return null;
        }

        Persona persona = empleado.getPersona();

        return new EmpleadoResponseDTO(
                empleado.getId(),
                persona.getId(),
                persona.getNombre(),
                persona.getApellido1(),
                persona.getApellido2(),
                persona.getDocIdentificacion(),
                persona.getDireccion(),
                empleado.getFechaAlta(),
                empleado.getEstado().name(),
                empleado.getSueldo(),
                empleado.getFoto(),
                usuarioId,
                username,
                emailAcceso,
                rol,
                telefonos,
                emails,
                grupos
        );
    }

    public Empleado toEntity(Persona persona, EmpleadoCreateDTO dto) {

        if (dto == null) {
            return null;
        }

        return Empleado.builder()
                .persona(persona)
                .fechaAlta(dto.fechaAlta())
                .estado(EstadoEmpleado.valueOf(dto.estado()))
                .sueldo(dto.sueldo())
                .foto(dto.foto())
                .turno(dto.turno())
                .build();
    }
}
