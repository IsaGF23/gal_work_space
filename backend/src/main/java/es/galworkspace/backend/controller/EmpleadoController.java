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

    private final EmpleadoService empleadoService;

    @GetMapping
    public List<EmpleadoResponseDTO> listarEmpelados() {
        return empleadoService.obtenerEmpleados();
    }

    @GetMapping("/{id}")
    public EmpleadoResponseDTO getEmpleado(@PathVariable Integer id) {
        return empleadoService.getEmpleadoResponseDTO(id);
    }

    @PostMapping
    public EmpleadoResponseDTO createEmpleado(@Valid @RequestBody EmpleadoCreateDTO dto) {
        return empleadoService.crearEmpleado(dto);
    }

    @PutMapping("/{id}")
    public EmpleadoResponseDTO updateEmpleado(@PathVariable Integer id, @Valid @RequestBody EmpleadoUpdateDTO dto) {
        return empleadoService.actualizarEmpleado(id, dto);
    }

    @PatchMapping("/{id}/estado")
    public void updateEstado(@PathVariable Integer id, @Valid @RequestBody EstadoDTO dto) {
        empleadoService.modificarEstado(id, dto);
    }

}
