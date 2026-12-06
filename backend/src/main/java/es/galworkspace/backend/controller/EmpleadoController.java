package es.galworkspace.backend.controller;

import es.galworkspace.backend.dto.empleados.*;
import es.galworkspace.backend.service.EmpleadoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/empleados")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
class EmpleadoController {

    private final EmpleadoService empleadoService;


    //GET: obtener todos los empleados
    @GetMapping
    public List<EmpleadoResponseDTO> listarEmpleados() {
        return empleadoService.obtenerEmpleados();
    }


    //GET: obtener un empleado
    @GetMapping("/{id}")
    public EmpleadoResponseDTO getEmpleado(@PathVariable Integer id) {
        return empleadoService.getEmpleadoResponseDTO(id);
    }


    //POST: dar de alta un empleado sin foto
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public EmpleadoResponseDTO createEmpleado(@Valid @RequestBody EmpleadoCreateDTO dto) {
        return empleadoService.crearEmpleado(dto);
    }


    //POST: dar de alta un empleado con foto
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public EmpleadoResponseDTO createEmpleadoConFoto(
            @Valid @RequestPart("datos") EmpleadoCreateDTO dto,
            @RequestPart(value = "foto", required = false) MultipartFile foto) {
        return empleadoService.crearEmpleado(dto, foto);
    }


    //PUT: modificar un empleado sin foto
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public EmpleadoResponseDTO updateEmpleado(@PathVariable Integer id, @Valid @RequestBody EmpleadoUpdateDTO dto) {
        return empleadoService.actualizarEmpleado(id, dto);
    }


    //PUT: modificar un empleado con foto
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public EmpleadoResponseDTO updateEmpleadoConFoto(
            @PathVariable Integer id,
            @Valid @RequestPart("datos") EmpleadoUpdateDTO dto,
            @RequestPart(value = "foto", required = false) MultipartFile foto) {
        return empleadoService.actualizarEmpleado(id, dto, foto);
    }


    //PATCH: modificar estado de un empleado
    @PatchMapping("/{id}/estado")
    public void updateEstado(@PathVariable Integer id, @Valid @RequestBody EstadoDTO dto) {
        empleadoService.modificarEstado(id, dto);
    }

}
