package es.galworkspace.backend.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "eventos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Evento extends EntidadBase {

    @Column(name = "descripcion_fecha_evento", length = 40)
    private String descripcionFechaEvento;

    @Column(name = "fecha_limite", nullable = false)
    private OffsetDateTime fechaLimite;

    @Column(nullable = false, length = 250)
    private String titulo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario_creador", nullable = false)
    private Usuario creador;
}
