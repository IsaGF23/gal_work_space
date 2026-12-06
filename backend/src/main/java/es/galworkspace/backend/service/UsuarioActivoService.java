
package es.galworkspace.backend.service;

import es.galworkspace.backend.exception.ApiException;
import es.galworkspace.backend.model.Usuario;
import es.galworkspace.backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UsuarioActivoService {

    private final UsuarioRepository usuarioRepo;


    // Obtener usuario activo
    public Usuario obtenerUsuarioActivo() {
        
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();

        if (autenticacion == null) {
            throw ApiException.forbidden("Usuario no autenticado.");
        }

        return usuarioRepo.findWithEmpleadoById(Integer.valueOf(autenticacion.getName()))
                .orElseThrow(() -> ApiException.forbidden("Usuario no válido."));
    }
}
