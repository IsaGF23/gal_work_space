package es.galworkspace.backend.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "personas")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Persona extends EntidadBase {

    @Column(nullable = false, length = 50)
    private String nombre;

    @Column(nullable = false, length = 50)
    private String apellido1;

    @Column(length = 50)
    private String apellido2;

    @Column(name = "doc_identificacion", nullable = false, length = 9, unique = true)
    private String docIdentificacion;
    
    @Column(nullable = false, length = 250)
    private String direccion;
}
