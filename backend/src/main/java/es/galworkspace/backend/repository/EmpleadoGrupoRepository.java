package es.galworkspace.backend.repository;

import es.galworkspace.backend.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface EmpleadoGrupoRepository extends JpaRepository<EmpleadoGrupo, Integer> {
    List<EmpleadoGrupo> findByEmpleadoId(Integer id);

    List<EmpleadoGrupo> findByGrupoId(Integer id);

    boolean existsByEmpleadoIdAndGrupoId(Integer empleadoId, Integer grupoId);

    void deleteByEmpleadoIdAndGrupoId(Integer empleadoId, Integer grupoId);
}
