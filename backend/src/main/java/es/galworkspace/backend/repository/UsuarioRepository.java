package es.galworkspace.backend.repository;

import es.galworkspace.backend.model.Usuario;
import org.springframework.data.jpa.repository.*;
import java.util.*;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByEmailAcceso(String email);

    @EntityGraph(attributePaths = { "empleado", "empleado.persona" })
    Optional<Usuario> findWithEmpleadoById(Integer id);

    Optional<Usuario> findByUsername(String username);

    Optional<Usuario> findByEmpleadoId(Integer empleadoId);

    boolean existsByUsername(String usernam);

    boolean existsByEmailAcceso(String email);
}
