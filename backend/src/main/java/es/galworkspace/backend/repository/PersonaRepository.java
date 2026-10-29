package es.galworkspace.backend.repository;

import es.galworkspace.backend.model.Persona;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonaRepository extends JpaRepository<Persona, Integer> {
    boolean existsByDocIdentificacion(String docIdentificacion);
}
