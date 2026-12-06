
package es.galworkspace.backend.controller;

import es.galworkspace.backend.dto.auth.LoginDTO;
import es.galworkspace.backend.dto.auth.UsuarioActivoResponseDTO;
import es.galworkspace.backend.model.Persona;
import es.galworkspace.backend.model.Usuario;
import es.galworkspace.backend.service.AuthService;
import es.galworkspace.backend.service.UsuarioActivoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final UsuarioActivoService usuarioActivoService;

    //POST: login
    @PostMapping("/login")
    public Object login(@Valid @RequestBody LoginDTO loginDTO) {
        return authService.login(loginDTO);
    }

    //GET: obtener informacion usuario activo
    @GetMapping("/usuario-activo")
    public UsuarioActivoResponseDTO getUsuarioActivo() {
        Usuario usuario = usuarioActivoService.obtenerUsuarioActivo();
        Persona persona = usuario.getEmpleado().getPersona();

        return new UsuarioActivoResponseDTO(
                usuario.getId(),
                usuario.getUsername(),
                usuario.getRol().name(),
                usuario.getEmpleado().getId(),
                persona.getNombre() + " " + persona.getApellido1()
        );
    }
}
