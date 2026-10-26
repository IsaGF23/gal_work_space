package es.galworkspace.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.OffsetDateTime;

@MappedSuperclass
@Getter
@Setter
public abstract class EntidadBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "creation_date", insertable = false, updatable = false)
    private OffsetDateTime creationDate;
    
    @Column(name = "update_date", insertable = false, updatable = false)
    private OffsetDateTime updateDate;
}
