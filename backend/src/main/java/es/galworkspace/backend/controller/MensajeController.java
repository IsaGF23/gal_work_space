
package es.galworkspace.backend.controller;

import es.galworkspace.backend.dto.contenidos.MensajeCreateDTO;
import es.galworkspace.backend.dto.contenidos.MensajeResponseDTO;
import es.galworkspace.backend.service.MensajeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/mensajes")
@RequiredArgsConstructor
class MensajeController {

    private final MensajeService mensajeService;


    //GET: obtener todos los mensajes
    @GetMapping
    public List<MensajeResponseDTO> listarMensajes() {
        return mensajeService.obtenerMensajes();
    }


    //GET: obtener un mensaje
    @GetMapping("/{id}")
    public MensajeResponseDTO getMensaje(@PathVariable Integer id) {
        return mensajeService.getMensajeResponseDTO(id);
    }


    //POST: dar de alta un nuevo mensaje
    @PostMapping
    public MensajeResponseDTO createMensaje(@Valid @RequestBody MensajeCreateDTO dto) {
        return mensajeService.crearMensaje(dto);
    }


    //PUT: modificar un mensaje
    @PutMapping("/{id}")
    public MensajeResponseDTO updateMensaje(@PathVariable Integer id, @Valid @RequestBody MensajeCreateDTO dto) {
        return mensajeService.editarMensaje(id, dto);
    }


    //DELETE: eliminar un mensaje
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMensaje(@PathVariable Integer id) {
        mensajeService.eliminarMensaje(id);
    }


    //PATCH: modificar el estado de un mensaje leido / no leido
    @PatchMapping("/{id}/leido")
    public boolean marcarComoLeido(@PathVariable Integer id) {
        return mensajeService.marcarComoLeido(id);
    }
}
