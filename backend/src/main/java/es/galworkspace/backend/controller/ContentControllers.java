package es.galworkspace.backend.controller;

import es.galworkspace.backend.dto.contenidos.*;
import es.galworkspace.backend.service.ContentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@RestController
@RequestMapping("/api/mensajes")
class MensajeController {
    final ContentService s;

    MensajeController(ContentService x) {
        s = x;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<MensajeResponseDTO> list() {
        return s.messages();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public MensajeResponseDTO get(@PathVariable Integer id) {
        return s.message(id);
    }

    @PostMapping
    public MensajeResponseDTO create(@Valid @RequestBody ContenidoCreateDTO d) {
        return s.createMessage(d);
    }

    @PutMapping("/{id}")
    public MensajeResponseDTO update(@PathVariable Integer id, @Valid @RequestBody ContenidoUpdateDTO d) {
        return s.updateMessage(id, d);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        s.deleteMessage(id);
    }

    @PatchMapping("/{id}/leido")
    public void read(@PathVariable Integer id) {
        s.read(id);
    }
}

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
