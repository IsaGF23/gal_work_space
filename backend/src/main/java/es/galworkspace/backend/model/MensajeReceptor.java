package es.galworkspace.backend.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "mensaje_receptor")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MensajeReceptor extends EntidadBase {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_mensaje", nullable = false)
    private Mensaje mensaje;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;
    
    @Column(name = "fecha_lectura")
    private OffsetDateTime fechaLectura;
}
