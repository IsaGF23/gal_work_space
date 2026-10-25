package es.galworkspace.backend.repository;

import es.galworkspace.backend.model.GrupoTarea;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface GrupoTareaRepository extends JpaRepository<GrupoTarea, Integer> {
    List<GrupoTarea> findByTareaId(Integer id);
}
