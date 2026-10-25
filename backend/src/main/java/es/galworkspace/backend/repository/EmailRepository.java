package es.galworkspace.backend.repository;

import es.galworkspace.backend.model.Email;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface EmailRepository extends JpaRepository<Email, Integer> {
    List<Email> findByPersonaId(Integer id);
}
