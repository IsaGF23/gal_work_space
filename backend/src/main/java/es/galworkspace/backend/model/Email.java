package es.galworkspace.backend.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "email")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Email extends EntidadBase {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_persona", nullable = false)
    private Persona persona;
    
    @Column(nullable = false, length = 50, unique = true)
    private String email;
}
