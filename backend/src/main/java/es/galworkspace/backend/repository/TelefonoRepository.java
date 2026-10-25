package es.galworkspace.backend.repository;

import es.galworkspace.backend.model.Telefono;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface TelefonoRepository extends JpaRepository<Telefono, Integer> {
    List<Telefono> findByPersonaId(Integer id);
}
