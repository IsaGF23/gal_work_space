
package es.galworkspace.backend.controller;

import es.galworkspace.backend.dto.contenidos.EventoCreateDTO;
import es.galworkspace.backend.dto.contenidos.EventoResponseDTO;
import es.galworkspace.backend.service.EventoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/eventos")
@RequiredArgsConstructor
class EventoController {

    private final EventoService eventoService;

    @GetMapping
    public List<EventoResponseDTO> listarEventos() {
        return eventoService.obtenerEventos();
    }

    @GetMapping("/{id}")
    public EventoResponseDTO getEvento(@PathVariable Integer id) {
        return eventoService.getEventoResponseDTO(id);
    }

    @PostMapping
    public EventoResponseDTO createEvento(@Valid @RequestBody EventoCreateDTO dto) {
        return eventoService.crearEvento(dto);
    }

    @PutMapping("/{id}")
    public EventoResponseDTO updateEvento(@PathVariable Integer id,
                                          @Valid @RequestBody EventoCreateDTO dto) {
        return eventoService.editarEvento(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void edeleteEvento(@PathVariable Integer id) {
        eventoService.eliminarEvento(id);
    }
}
