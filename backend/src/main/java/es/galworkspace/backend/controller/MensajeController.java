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
