package es.galworkspace.backend.repository;

import es.galworkspace.backend.model.TareaReceptor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface TareaReceptorRepository extends JpaRepository<TareaReceptor, Integer> {
    List<TareaReceptor> findByTareaId(Integer id);

    boolean existsByTareaIdAndEmpleadoId(Integer tareaId, Integer empleadoId);
}
