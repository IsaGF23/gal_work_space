package es.galworkspace.backend.controller;

import es.galworkspace.backend.dto.grupos.*;
import es.galworkspace.backend.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/grupos")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
class GrupoController {

    private final GrupoService grupoService;


    //GET: obtener todos los grupos
    @GetMapping
    public List<GrupoResponseDTO> listarGrupos() {
        return grupoService.obtenerGrupos();
    }


    //GET: obtener un grupo
    @GetMapping("/{id}")
    public GrupoResponseDTO getGrupo(@PathVariable Integer id) {
        return grupoService.getGrupoResponseDTO(id);
    }


    //POST: dar de alta un nuevo grupo
    @PostMapping
    public GrupoResponseDTO createGrupo(@Valid @RequestBody GrupoCreateDTO dto) {
        return grupoService.crearGrupo(dto);
    }


    //PUT: modificar un grupo
    @PutMapping("/{id}")
    public GrupoResponseDTO updateGrupo(@PathVariable Integer id, @Valid @RequestBody GrupoUpdateDTO dto) {
        return grupoService.actualizarGrupo(id, dto);
    }


    //DELETE: eliminar un grupo
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGrupo(@PathVariable Integer id) {
        grupoService.eliminarGrupo(id);
    }
}
