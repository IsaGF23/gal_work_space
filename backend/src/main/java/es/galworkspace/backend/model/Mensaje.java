package es.galworkspace.backend.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "mensajes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Mensaje extends EntidadBase {

    @Column(nullable = false, length = 40)
    private String titulo;

    @Column(nullable = false, length = 250)
    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario_creador", nullable = false)
    private Usuario creador;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Importancia importancia;
}
