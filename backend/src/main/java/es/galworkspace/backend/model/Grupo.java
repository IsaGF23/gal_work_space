package es.galworkspace.backend.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "grupos")
@Getter
@Setter
@NoArgsConstructor
public class Grupo extends BaseEntity {
    @Column(name = "nombre_grupo", nullable = false, length = 30, unique = true)
    private String nombreGrupo;
    @Column(name = "descripcion_grupo", nullable = false, length = 250)
    private String descripcionGrupo;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoGrupo tipo;
}
