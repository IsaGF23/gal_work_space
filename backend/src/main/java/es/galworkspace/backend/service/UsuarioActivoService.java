package es.galworkspace.backend.service;

import es.galworkspace.backend.exception.ApiException;
import es.galworkspace.backend.model.Usuario;
import es.galworkspace.backend.repository.UsuarioRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class UsuarioActivoService {
    private final UsuarioRepository repo;

    public UsuarioActivoService(UsuarioRepository r) {
        repo = r;
    }

    public Usuario get() {
        var a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null)
            throw ApiException.forbidden("Usuario no autenticado.");
        return repo.findWithEmpleadoById(Integer.valueOf(a.getName()))
                .orElseThrow(() -> ApiException.forbidden("Usuario no válido."));
    }
}
