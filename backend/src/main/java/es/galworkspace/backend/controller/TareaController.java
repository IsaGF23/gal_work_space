
package es.galworkspace.backend.controller;

import es.galworkspace.backend.dto.contenidos.TareaCreateDTO;
import es.galworkspace.backend.dto.contenidos.TareaResponseDTO;
import es.galworkspace.backend.service.TareaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tareas")
@RequiredArgsConstructor
class TareaController {

    private final TareaService tareaService;

    @GetMapping
    public List<TareaResponseDTO> listarTareas() {
        return tareaService.obtenerTareas();
    }

    @GetMapping("/{id}")
    public TareaResponseDTO getTarea(@PathVariable Integer id) {
        return tareaService.getTareaResponseDTO(id);
    }

    @PostMapping
    public TareaResponseDTO createTarea(@Valid @RequestBody TareaCreateDTO dto) {
        return tareaService.crearTarea(dto);
    }

    @PutMapping("/{id}")
    public TareaResponseDTO updateTarea(@PathVariable Integer id, @Valid @RequestBody TareaCreateDTO dto) {
        return tareaService.editarTarea(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTarea(@PathVariable Integer id) {
        tareaService.eliminarTarea(id);
    }

    @PatchMapping("/{id}/completar")
    public TareaResponseDTO completarTarea(@PathVariable Integer id) {
        return tareaService.completarTarea(id);
    }
}
