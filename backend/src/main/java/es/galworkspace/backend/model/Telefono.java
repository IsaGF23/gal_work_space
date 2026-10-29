package es.galworkspace.backend.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "telefonos")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Telefono extends EntidadBase {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_persona", nullable = false)
    private Persona persona;
    
    @Column(nullable = false, length = 20)
    private String numero;
}
