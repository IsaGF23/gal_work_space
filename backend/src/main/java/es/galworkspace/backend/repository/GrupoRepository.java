package es.galworkspace.backend.repository;

import es.galworkspace.backend.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface GrupoRepository extends JpaRepository<Grupo, Integer> {
    Optional<Grupo> findByTipo(TipoGrupo t);

    Optional<Grupo> findByNombreGrupo(String n);

    Optional<Grupo> findByRefGrupo(String ref);

    List<Grupo> findByTipoOrderByIdAsc(TipoGrupo t);
}
