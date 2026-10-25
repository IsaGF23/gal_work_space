package es.galworkspace.backend.repository;

import es.galworkspace.backend.model.GrupoMensaje;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface GrupoMensajeRepository extends JpaRepository<GrupoMensaje, Integer> {
    List<GrupoMensaje> findByMensajeId(Integer id);
}
