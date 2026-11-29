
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

    @GetMapping
    public List<MensajeResponseDTO> listarMensajes() {
        return mensajeService.obtenerMensajes();
    }

    @GetMapping("/{id}")
    public MensajeResponseDTO getMensaje(@PathVariable Integer id) {
        return mensajeService.getMensajeResponseDTO(id);
    }

    @PostMapping
    public MensajeResponseDTO createMensaje(@Valid @RequestBody MensajeCreateDTO dto) {
        return mensajeService.crearMensaje(dto);
    }

    @PutMapping("/{id}")
    public MensajeResponseDTO updateMensaje(@PathVariable Integer id, @Valid @RequestBody MensajeCreateDTO dto) {
        return mensajeService.editarMensaje(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMensaje(@PathVariable Integer id) {
        mensajeService.eliminarMensaje(id);
    }

    @PatchMapping("/{id}/leido")
    public boolean marcarComoLeido(@PathVariable Integer id) {
        return mensajeService.marcarComoLeido(id);
    }
}
