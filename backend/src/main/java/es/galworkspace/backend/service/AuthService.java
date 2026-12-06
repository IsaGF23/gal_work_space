
package es.galworkspace.backend.service;

import es.galworkspace.backend.dto.auth.*;
import es.galworkspace.backend.exception.ApiException;
import es.galworkspace.backend.model.Persona;
import es.galworkspace.backend.model.Usuario;
import es.galworkspace.backend.repository.UsuarioRepository;
import es.galworkspace.backend.security.JwtService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;


    // Comprueba las credenciales del usuario y, si son correctas, genera el token JWT con sus datos.
    @Transactional(readOnly = true)
    public LoginResponseDTO login(LoginDTO d) {
        Usuario usuario = users.findByEmailAcceso(d.email_acceso())
                .orElseThrow(() -> ApiException.unauthorized("Credenciales inválidas."));

        if (!encoder.matches(d.password(), usuario.getPasswordHash())) {
            throw ApiException.unauthorized("Credenciales inválidas.");
        }

        Persona persona = usuario.getEmpleado().getPersona();

        return new LoginResponseDTO(
                jwt.create(usuario.getId(), usuario.getRol().name()),
                usuario.getId(),
                usuario.getUsername(),
                usuario.getRol().name(),
                usuario.getEmpleado().getId(),
                persona.getNombre() + " " + persona.getApellido1()
        );
    }

    // Busca un usuario por su identificador y devuelve un error si no existe.
    @Transactional(readOnly = true)
    public Usuario byId(Integer id) {
        return users.findById(id)
                .orElseThrow(() -> ApiException.notFound("Usuario no encontrado."));
    }
}
