
package es.galworkspace.backend.mapper;

import org.springframework.stereotype.Component;

import es.galworkspace.backend.dto.contenidos.EventoCreateDTO;
import es.galworkspace.backend.dto.contenidos.EventoResponseDTO;
import es.galworkspace.backend.model.Evento;

@Component
public class EventoMapper {

    public EventoResponseDTO toDTO(Evento evento, String nombreCreador) {

        if (evento == null) {
            return null;
        }

        return EventoResponseDTO.builder()
                .id(evento.getId())
                .descripcionFechaEvento(evento.getDescripcionFechaEvento())
                .fechaLimite(evento.getFechaLimite())
                .titulo(evento.getTitulo())
                .descripcion(evento.getDescripcion())
                .creadorId(evento.getCreador().getId())
                .creador(nombreCreador)
                .fechaCreacion(evento.getCreationDate() == null
                        ? null
                        : evento.getCreationDate().toString())
                .build();
    }

    public Evento toEntity(EventoCreateDTO dto) {

        if (dto == null) {
            return null;
        }

        return Evento.builder()
                .descripcionFechaEvento(
                        dto.descripcion_fecha_evento() == null
                                ? null
                                : dto.descripcion_fecha_evento().trim())
                .fechaLimite(dto.fecha_limite())
                .titulo(dto.titulo().trim())
                .descripcion(dto.descripcion().trim())
                .build();
    }

    public void actualizarEntidad(Evento evento, EventoCreateDTO dto) {

        if (evento == null || dto == null) {
            return;
        }

        evento.setDescripcionFechaEvento(
                dto.descripcion_fecha_evento() == null
                        ? null
                        : dto.descripcion_fecha_evento().trim());
        evento.setFechaLimite(dto.fecha_limite());
        evento.setTitulo(dto.titulo().trim());
        evento.setDescripcion(dto.descripcion().trim());
    }
}
