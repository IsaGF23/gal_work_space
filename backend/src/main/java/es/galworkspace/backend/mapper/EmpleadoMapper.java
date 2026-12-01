
package es.galworkspace.backend.mapper;

import java.util.List;
import org.springframework.stereotype.Component;

import es.galworkspace.backend.dto.empleados.EmpleadoCreateDTO;
import es.galworkspace.backend.dto.empleados.EmpleadoResponseDTO;
import es.galworkspace.backend.dto.empleados.EmpleadoUpdateDTO;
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

        return EmpleadoResponseDTO.builder()
                .id(empleado.getId())
                .personaId(persona.getId())
                .nombre(persona.getNombre())
                .apellido1(persona.getApellido1())
                .apellido2(persona.getApellido2())
                .docIdentificacion(persona.getDocIdentificacion())
                .direccion(persona.getDireccion())
                .fechaAlta(empleado.getFechaAlta())
                .estado(empleado.getEstado().name())
                .sueldo(empleado.getSueldo())
                .foto(empleado.getFoto())
                .usuarioId(usuarioId)
                .username(username)
                .emailAcceso(emailAcceso)
                .rol(rol)
                .telefonos(telefonos)
                .emails(emails)
                .grupos(grupos)
                .build();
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

    public void actualizarEntidad(Empleado empleado, EmpleadoUpdateDTO dto) {

        if (empleado == null || dto == null) {
            return;
        }

        empleado.setEstado(
                EstadoEmpleado.valueOf(dto.estado())
        );

        empleado.setSueldo(dto.sueldo());
        if (dto.foto() != null) {
            empleado.setFoto(dto.foto());
        }
    }
}
