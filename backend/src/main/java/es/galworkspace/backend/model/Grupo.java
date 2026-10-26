package es.galworkspace.backend.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "grupos")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Grupo extends EntidadBase {

    @Column(name = "ref_grupo", nullable = false, length = 30, unique = true)
    private String refGrupo;

    @Column(name = "nombre_grupo", nullable = false, length = 30, unique = true)
    private String nombreGrupo;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoGrupo tipo;
}
