package es.galworkspace.backend.repository;

import es.galworkspace.backend.model.MensajeReceptor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface MensajeReceptorRepository extends JpaRepository<MensajeReceptor, Integer> {
    List<MensajeReceptor> findByMensajeId(Integer id);

    Optional<MensajeReceptor> findByMensajeIdAndEmpleadoId(Integer m, Integer e);

    boolean existsByMensajeIdAndFechaLecturaIsNotNull(Integer id);
}
