package es.galworkspace.backend.controller;

import es.galworkspace.backend.dto.auth.LoginDTO;
import es.galworkspace.backend.service.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService s;
    private final UsuarioActivoService current;

    public AuthController(AuthService s, UsuarioActivoService current) {
        this.s = s;
        this.current = current;
    }

    @PostMapping("/login")
    public Object login(@Valid @RequestBody LoginDTO d) {
        return s.login(d);
    }

    @GetMapping("/me")
    public Object me() {
        var u = current.get();
        var p = u.getEmpleado().getPersona();
        return new Object() {
            public final Integer usuarioId = u.getId();
            public final String username = u.getUsername();
            public final String rol = u.getRol().name();
            public final Integer empleadoId = u.getEmpleado().getId();
            public final String nombreCompleto = p.getNombre() + " " + p.getApellido1();
        };
    }
}
