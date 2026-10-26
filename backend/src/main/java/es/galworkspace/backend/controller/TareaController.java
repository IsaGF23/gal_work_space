package es.galworkspace.backend.controller;

import es.galworkspace.backend.dto.contenidos.*;
import es.galworkspace.backend.service.ContentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@RestController
@RequestMapping("/api/tareas")
class TareaController {
    final ContentService s;

    TareaController(ContentService x) {
        s = x;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<TareaResponseDTO> list() {
        return s.tasks();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public TareaResponseDTO get(@PathVariable Integer id) {
        return s.task(id);
    }

    @PostMapping
    public TareaResponseDTO create(@Valid @RequestBody ContenidoCreateDTO d) {
        return s.createTask(d);
    }

    @PutMapping("/{id}")
    public TareaResponseDTO update(@PathVariable Integer id, @Valid @RequestBody ContenidoUpdateDTO d) {
        return s.updateTask(id, d);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        s.deleteTask(id);
    }

    @PatchMapping("/{id}/completar")
    public TareaResponseDTO complete(@PathVariable Integer id) {
        return s.complete(id);
    }
}
