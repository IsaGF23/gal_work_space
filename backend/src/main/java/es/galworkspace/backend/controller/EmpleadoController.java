package es.galworkspace.backend.controller;

import es.galworkspace.backend.dto.empleados.*;
import es.galworkspace.backend.service.*;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@RestController
@RequestMapping("/api/empleados")
@PreAuthorize("hasRole('ADMIN')")
class EmpleadoController {
    final EmpleadoService s;

    EmpleadoController(EmpleadoService x) {
        s = x;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<EmpleadoResponseDTO> list() {
        return s.list();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public EmpleadoResponseDTO get(@PathVariable Integer id) {
        return s.one(id);
    }

    @PostMapping
    public EmpleadoResponseDTO create(@Valid @RequestBody EmpleadoCreateDTO d) {
        return s.create(d);
    }

    @PutMapping("/{id}")
    public EmpleadoResponseDTO update(@PathVariable Integer id, @Valid @RequestBody EmpleadoUpdateDTO d) {
        return s.update(id, d);
    }

    @PatchMapping("/{id}/estado")
    public void state(@PathVariable Integer id, @Valid @RequestBody EstadoDTO d) {
        s.state(id, d);
    }

}
