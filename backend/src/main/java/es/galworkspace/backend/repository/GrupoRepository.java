package es.galworkspace.backend.repository;

import es.galworkspace.backend.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface GrupoRepository extends JpaRepository<Grupo, Integer> {
    Optional<Grupo> findByTipo(TipoGrupo tipoGrupo);

    Optional<Grupo> findByNombreGrupo(String nombreGrupo);

    Optional<Grupo> findByRefGrupo(String refGrupo);

    List<Grupo> findByTipoOrderByIdAsc(TipoGrupo tipoGrupo);
}
