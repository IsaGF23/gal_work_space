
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


    //GET: obtener todas las tareas
    @GetMapping
    public List<TareaResponseDTO> listarTareas() {
        return tareaService.obtenerTareas();
    }


    //GET: obtener una tarea
    @GetMapping("/{id}")
    public TareaResponseDTO getTarea(@PathVariable Integer id) {
        return tareaService.getTareaResponseDTO(id);
    }


    //POST: dar de alta una nueva tarea
    @PostMapping
    public TareaResponseDTO createTarea(@Valid @RequestBody TareaCreateDTO dto) {
        return tareaService.crearTarea(dto);
    }


    //PUT: modificar una tarea
    @PutMapping("/{id}")
    public TareaResponseDTO updateTarea(@PathVariable Integer id, @Valid @RequestBody TareaCreateDTO dto) {
        return tareaService.editarTarea(id, dto);
    }


    //DELETE: eliminar una tarea
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTarea(@PathVariable Integer id) {
        tareaService.eliminarTarea(id);
    }


    //PATCH: registrar una tarea completada hecha /no hecha
    @PatchMapping("/{id}/completar")
    public TareaResponseDTO completarTarea(@PathVariable Integer id) {
        return tareaService.completarTarea(id);
    }
}
