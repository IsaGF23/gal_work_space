package es.galworkspace.backend.controller;

import es.galworkspace.backend.dto.empleados.*;
import es.galworkspace.backend.service.EmpleadoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/empleados")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
class EmpleadoController {

    private final EmpleadoService s;

    @GetMapping
    public List<EmpleadoResponseDTO> listarEmpelados() {
        return s.obtenerEmpleados();
    }

    @GetMapping("/{id}")
    public EmpleadoResponseDTO getEmpleado(@PathVariable Integer id) {
        return s.getEmpleadoResponseDTO(id);
    }

    @PostMapping
    public EmpleadoResponseDTO create(@Valid @RequestBody EmpleadoCreateDTO d) {
        return s.crearEmpleado(d);
    }

    @PutMapping("/{id}")
    public EmpleadoResponseDTO updateEmpleado(@PathVariable Integer id, @Valid @RequestBody EmpleadoUpdateDTO d) {
        return s.actualizarEmpleado(id, d);
    }

    @PatchMapping("/{id}/estado")
    public void updateEstado(@PathVariable Integer id, @Valid @RequestBody EstadoDTO d) {
        s.modificarEstado(id, d);
    }

}
