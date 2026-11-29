package es.galworkspace.backend.mapper;

import org.springframework.stereotype.Component;

import es.galworkspace.backend.dto.contenidos.TareaCreateDTO;
import es.galworkspace.backend.dto.contenidos.TareaResponseDTO;
import es.galworkspace.backend.model.Importancia;
import es.galworkspace.backend.model.Tarea;

@Component
public class TareaMapper {

    public TareaResponseDTO toDTO(Tarea tarea, String nombreCreador) {

        if (tarea == null) {
            return null;
        }

        return TareaResponseDTO.builder()
                .id(tarea.getId())
                .titulo(tarea.getTitulo())
                .descripcion(tarea.getDescripcion())
                .importancia(tarea.getImportancia().name())
                .estado(tarea.isEstado())
                .creadorId(tarea.getCreador().getId())
                .creador(nombreCreador)
                .fechaCreacion(tarea.getCreationDate() == null
                        ? null
                        : tarea.getCreationDate().toString())
                .completadorId(tarea.getCompletador() == null
                        ? null
                        : tarea.getCompletador().getId())
                .fechaCompletada(tarea.getFechaCompletada() == null
                        ? null
                        : tarea.getFechaCompletada().toString())
                .build();
    }

    public Tarea toEntity(TareaCreateDTO dto) {

        if (dto == null) {
            return null;
        }

        return Tarea.builder()
                .titulo(dto.titulo().trim())
                .descripcion(dto.descripcion().trim())
                .build();
    }

    public void actualizarEntidad(Tarea tarea, TareaCreateDTO dto) {
        if (tarea == null || dto == null) {
            return;
        }

        tarea.setTitulo(dto.titulo().trim());
        tarea.setDescripcion(dto.descripcion().trim());
        tarea.setImportancia(Importancia.valueOf(dto.importancia()));
    }

}
