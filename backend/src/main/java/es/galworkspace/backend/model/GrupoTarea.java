package es.galworkspace.backend.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "grupo_tarea")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GrupoTarea extends EntidadBase {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tarea", nullable = false)
    private Tarea tarea;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_grupo", nullable = false)
    private Grupo grupo;
}
