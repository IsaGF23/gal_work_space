package es.galworkspace.backend.repository;

import es.galworkspace.backend.model.*;
import org.springframework.data.jpa.repository.*;
import java.util.*;

public interface EmpleadoRepository extends JpaRepository<Empleado, Integer> {
    List<Empleado> findAllByOrderByIdAsc();
}
