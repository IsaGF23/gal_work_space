
package es.galworkspace.backend.repository;

import es.galworkspace.backend.model.MensajeReceptor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MensajeReceptorRepository
        extends JpaRepository<MensajeReceptor, Integer> {

    List<MensajeReceptor> findByMensajeId(Integer id);

    Optional<MensajeReceptor> findByMensajeIdAndEmpleadoId(
            Integer mensajeId,
            Integer empleadoId);

    boolean existsByMensajeIdAndEmpleadoId(
            Integer mensajeId,
            Integer empleadoId);

    boolean existsByMensajeIdAndFechaLecturaIsNotNull(
            Integer id);
}
