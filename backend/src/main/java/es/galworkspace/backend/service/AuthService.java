package es.galworkspace.backend.service;

import es.galworkspace.backend.dto.auth.*;
import es.galworkspace.backend.exception.ApiException;
import es.galworkspace.backend.model.Usuario;
import es.galworkspace.backend.repository.UsuarioRepository;
import es.galworkspace.backend.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UsuarioRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UsuarioRepository u, PasswordEncoder e, JwtService j) {
        users = u;
        encoder = e;
        jwt = j;
    }

    @Transactional(readOnly = true)
    public LoginResponseDTO login(LoginDTO d) {
        Usuario u = users.findByEmailAcceso(d.email_acceso())
                .orElseThrow(() -> ApiException.bad("Credenciales inválidas."));
        if (!encoder.matches(d.password(), u.getPasswordHash()))
            throw ApiException.bad("Credenciales inválidas.");
        var p = u.getEmpleado().getPersona();
        return new LoginResponseDTO(jwt.create(u.getId(), u.getRol().name()), u.getId(), u.getUsername(),
                u.getRol().name(), u.getEmpleado().getId(), p.getNombre() + " " + p.getApellido1());
    }

    public Usuario byId(Integer id) {
        return users.findById(id).orElseThrow(() -> ApiException.notFound("Usuario no encontrado."));
    }
}
