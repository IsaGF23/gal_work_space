package es.galworkspace.backend.repository;

import es.galworkspace.backend.model.Usuario;
import org.springframework.data.jpa.repository.*;
import java.util.*;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByEmailAcceso(String v);

    @EntityGraph(attributePaths = { "empleado", "empleado.persona" })
    Optional<Usuario> findWithEmpleadoById(Integer id);

    Optional<Usuario> findByUsername(String v);

    Optional<Usuario> findByEmpleadoId(Integer empleadoId);

    boolean existsByUsername(String v);

    boolean existsByEmailAcceso(String v);
}
