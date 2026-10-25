package es.galworkspace.backend.repository;

import es.galworkspace.backend.model.GrupoEvento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface GrupoEventoRepository extends JpaRepository<GrupoEvento, Integer> {
    List<GrupoEvento> findByEventoId(Integer id);
}
