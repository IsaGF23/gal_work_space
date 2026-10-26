package es.galworkspace.backend.controller;

import es.galworkspace.backend.dto.contenidos.*;
import es.galworkspace.backend.service.ContentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@RestController
@RequestMapping("/api/eventos")
class EventoController {
    final ContentService s;

    EventoController(ContentService x) {
        this.s = x;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<EventoResponseDTO> list() {
        return s.events();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public EventoResponseDTO get(@PathVariable Integer id) {
        return s.event(id);
    }

    @PostMapping
    public EventoResponseDTO create(@Valid @RequestBody EventoCreateDTO d) {
        return s.createEvent(d);
    }

    @PutMapping("/{id}")
    public EventoResponseDTO update(@PathVariable Integer id, @Valid @RequestBody EventoUpdateDTO d) {
        return s.updateEvent(id, d);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        s.deleteEvent(id);
    }
}
