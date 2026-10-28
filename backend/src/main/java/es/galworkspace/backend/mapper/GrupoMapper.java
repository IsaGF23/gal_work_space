package es.galworkspace.backend.mapper;

import java.util.List;
import org.springframework.stereotype.Component;
import es.galworkspace.backend.dto.grupos.GrupoCreateDTO;
import es.galworkspace.backend.dto.grupos.GrupoResponseDTO;
import es.galworkspace.backend.dto.grupos.GrupoUpdateDTO;
import es.galworkspace.backend.model.Grupo;
import es.galworkspace.backend.model.TipoGrupo;

@Component
public class GrupoMapper {

    public GrupoResponseDTO toDTO(Grupo grupo, List<Integer> empleadosIds) {

        if (grupo == null) {
            return null;
        }

        return GrupoResponseDTO.builder()
                .id(grupo.getId())
                .refGrupo(grupo.getRefGrupo())
                .nombre(grupo.getNombreGrupo())
                .tipo(grupo.getTipo().name())
                .empleados(empleadosIds)
                .build();
    }

    public Grupo toEntity(GrupoCreateDTO dto, String ref) {

        if (dto == null) {
            return null;
        }

        return Grupo.builder()
                .nombreGrupo(dto.nombre().trim())
                .refGrupo(ref)
                .tipo(TipoGrupo.departamento)
                .build();
    }

    public void actualizarEntidad(
            Grupo grupo,
            GrupoUpdateDTO dto,
            String ref) {

        if (grupo == null || dto == null) {
            return;
        }

        grupo.setNombreGrupo(dto.nombre().trim());
        grupo.setRefGrupo(ref);
    }
}
