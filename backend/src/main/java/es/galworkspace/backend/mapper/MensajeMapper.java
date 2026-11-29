
package es.galworkspace.backend.mapper;

import org.springframework.stereotype.Component;

import es.galworkspace.backend.dto.contenidos.MensajeCreateDTO;
import es.galworkspace.backend.dto.contenidos.MensajeResponseDTO;
import es.galworkspace.backend.model.Importancia;
import es.galworkspace.backend.model.Mensaje;

@Component
public class MensajeMapper {

    public MensajeResponseDTO toDTO(Mensaje mensaje, String nombreCreador, Boolean leido, Boolean todosLeidos) {

        if (mensaje == null) {
            return null;
        }

        return MensajeResponseDTO.builder()
                .id(mensaje.getId())
                .titulo(mensaje.getTitulo())
                .descripcion(mensaje.getDescripcion())
                .importancia(mensaje.getImportancia().name())
                .creadorId(mensaje.getCreador().getId())
                .creador(nombreCreador)
                .fechaCreacion(mensaje.getCreationDate() == null
                        ? null
                        : mensaje.getCreationDate().toString())
                .leido(leido)
                .todosLeidos(todosLeidos)
                .build();
    }

    public Mensaje toEntity(MensajeCreateDTO dto) {

        if (dto == null) {
            return null;
        }

        return Mensaje.builder()
                .titulo(dto.titulo().trim())
                .descripcion(dto.descripcion().trim())
                .importancia(Importancia.valueOf(dto.importancia()))
                .build();
    }

    public void actualizarEntidad(Mensaje mensaje, MensajeCreateDTO dto) {
        if (mensaje == null || dto == null) {
            return;
        }

        mensaje.setTitulo(dto.titulo().trim());
        mensaje.setDescripcion(dto.descripcion().trim());
        mensaje.setImportancia(Importancia.valueOf(dto.importancia()));
    }
}
