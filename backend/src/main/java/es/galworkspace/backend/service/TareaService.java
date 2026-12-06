
package es.galworkspace.backend.service;

import es.galworkspace.backend.dto.contenidos.*;
import es.galworkspace.backend.exception.ApiException;
import es.galworkspace.backend.mapper.TareaMapper;
import es.galworkspace.backend.model.*;
import es.galworkspace.backend.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TareaService {

    private final UsuarioActivoService usuarioActivoService;
    private final GrupoRepository grupoRepo;
    private final EmpleadoRepository empleadoRepo;
    private final EmpleadoGrupoRepository empleadoGrupoRepo;
    private final TareaRepository tareaRepo;
    private final GrupoTareaRepository grupoTareaRepo;
    private final TareaReceptorRepository tareaReceptorRepo;
    private final GrupoService grupoService;
    private final TareaMapper tareaMapper;


    // Obtiene todas las tareas que ha creado el usuario o de las que es destinatario.
    @Transactional(readOnly = true)
    public List<TareaResponseDTO> obtenerTareas() {
        Usuario usuario = usuarioActivoService.obtenerUsuarioActivo();
        Integer usuarioId = usuario.getId();
        Integer empleadoId = usuario.getEmpleado().getId();

        return tareaRepo.findAll().stream()
                .filter(tarea -> tarea.getCreador().getId().equals(usuarioId)
                        || tareaReceptorRepo.findByTareaId(tarea.getId())
                                .stream()
                                .anyMatch(receptor ->
                                        receptor.getEmpleado().getId().equals(empleadoId)))
                .map(this::construirRespuestaTarea)
                .toList();
    }


    // Busca una tarea por su ID
    @Transactional(readOnly = true)
    public Tarea obtenerTarea(Integer id) {
        return tareaRepo.findById(id)
                .orElseThrow(() -> ApiException.notFound("Tarea no encontrada."));
    }


    // Obtiene los datos de una tarea y comprueba que el usuario tenga permiso para verla.
    @Transactional(readOnly = true)
    public TareaResponseDTO getTareaResponseDTO(Integer id) {

        Tarea tarea = obtenerTarea(id);
        
        comprobarAcceso(tarea);
        return construirRespuestaTarea(tarea);
    }


    // Comprueba que el usuario sea el creador o uno de los destinatarios de la tarea.
    private void comprobarAcceso(Tarea tarea) {

        Usuario usuario = usuarioActivoService.obtenerUsuarioActivo();

        boolean esCreador = tarea.getCreador().getId().equals(usuario.getId());

        boolean esDestinatario = tareaReceptorRepo.existsByTareaIdAndEmpleadoId(
                        tarea.getId(),
                        usuario.getEmpleado().getId());

        if (!esCreador && !esDestinatario) {
            throw ApiException.notFound("Tarea no encontrada.");
        }
    }


    // Convierte la tarea en un DTO para devolverlo al frontend.
    private TareaResponseDTO construirRespuestaTarea(Tarea tarea) {
        return tareaMapper.toDTO( tarea, obtenerNombreCompleto(tarea.getCreador()));
    }


    // Devuelve el nombre completo del usuario que ha creado la tarea.
    private String obtenerNombreCompleto(Usuario usuario) {

        Persona persona = usuario.getEmpleado().getPersona();

        return persona.getNombre() + " "
                + persona.getApellido1()
                + (persona.getApellido2() == null
                        || persona.getApellido2().isBlank()
                        ? ""
                        : " " + persona.getApellido2());
    }


    // Crea una tarea nueva y guarda sus grupos y empleados destinatarios.
    @Transactional
    public TareaResponseDTO crearTarea(TareaCreateDTO dto) {
        Tarea tarea = tareaMapper.toEntity(dto);

        tarea.setImportancia(Importancia.valueOf(dto.importancia()));
        tarea.setCreador(usuarioActivoService.obtenerUsuarioActivo());
        tarea.setEstado(false);
        tarea.setCompletador(null);
        tarea.setFechaCompletada(null);

        tareaRepo.save(tarea);

        sincronizarGrupos(tarea, dto.destinatarios());
        sincronizarDestinatarios(tarea, dto.destinatarios());

        return construirRespuestaTarea(tarea);
    }


    // Actualiza una tarea si el usuario es su creador y todavía no está completada.
    @Transactional
    public TareaResponseDTO editarTarea(Integer id, TareaCreateDTO dto) {
        Tarea tarea = obtenerTarea(id);
        Usuario usuarioActivo = usuarioActivoService.obtenerUsuarioActivo();

        if (!tarea.getCreador().getId().equals(usuarioActivo.getId())) {
            throw ApiException.forbidden("Solo el creador puede editar la tarea.");
        }

        if (tarea.isEstado()) {
            throw ApiException.conflict("No se puede editar una tarea ya hecha.");
        }

        tareaMapper.actualizarEntidad(tarea, dto);

        grupoTareaRepo.deleteAll(grupoTareaRepo.findByTareaId(id));
        grupoTareaRepo.flush();
        tareaReceptorRepo.deleteAll(tareaReceptorRepo.findByTareaId(id));
        tareaReceptorRepo.flush();

        sincronizarGrupos(tarea, dto.destinatarios());
        sincronizarDestinatarios(tarea, dto.destinatarios());

        return construirRespuestaTarea(tarea);
    }


    // Obtiene los grupos seleccionados como destinatarios y comprueba que sean válidos.
    private Set<Integer> obtenerGrupos(DestinatariosDTO destinatarios) {
        if (destinatarios == null) {
            throw ApiException.bad("Debe indicar destinatarios.");
        }

        Set<Integer> ids = new LinkedHashSet<>();

        if (destinatarios.paraGeneral()) {
            ids.add(grupoService.obtenerGrupoGeneral().getId());
        }

        if (destinatarios.gruposDepartamento() != null) {
            for (Integer id : destinatarios.gruposDepartamento()) {
                Grupo grupo = grupoRepo.findById(id)
                        .orElseThrow(() -> ApiException.notFound("Grupo no encontrado."));

                if (grupo.getTipo() != TipoGrupo.departamento) {
                    throw ApiException.bad("Solo se admiten departamentos.");
                }

                ids.add(id);
            }
        }

        return ids;
    }


    // Obtiene todos los empleados destinatarios
    private Set<Integer> obtenerEmpleadosDestinatarios(DestinatariosDTO destinatarios) {

        Set<Integer> ids = new LinkedHashSet<>();

        for (Integer grupoId : obtenerGrupos(destinatarios)) {
            ids.addAll(empleadoGrupoRepo.findByGrupoId(grupoId)
                            .stream()
                            .map(relacion -> relacion.getEmpleado().getId())
                            .toList());
        }

        if (destinatarios.empleados() != null) {
            ids.addAll(destinatarios.empleados());
        }

        if (ids.isEmpty()) {
            throw ApiException.bad("Debe existir al menos un destinatario efectivo.");
        }

        return ids;
    }


    // Guarda la relación entre la tarea y los grupos seleccionados.
    private void sincronizarGrupos(Tarea tarea, DestinatariosDTO destinatarios) {

        for (Integer grupoId : obtenerGrupos(destinatarios)) {

            GrupoTarea relacion = new GrupoTarea();

            relacion.setTarea(tarea);

            relacion.setGrupo(grupoRepo.findById(grupoId)
                    .orElseThrow(() -> ApiException.notFound("Grupo no encontrado.")));

            grupoTareaRepo.save(relacion);
        }
    }


    // Guarda la relación entre la tarea y cada uno de los empleados destinatarios.
    private void sincronizarDestinatarios(Tarea tarea, DestinatariosDTO destinatarios) {

        for (Integer empleadoId : obtenerEmpleadosDestinatarios(destinatarios)) {

            Empleado empleado = empleadoRepo.findById(empleadoId)
                    .orElseThrow(() -> ApiException.notFound("Empleado no encontrado."));

            TareaReceptor relacion = new TareaReceptor();
            relacion.setTarea(tarea);
            relacion.setEmpleado(empleado);

            tareaReceptorRepo.save(relacion);
        }
    }


    // Elimina una tarea
    @Transactional
    public void eliminarTarea(Integer id) {

        Tarea tarea = obtenerTarea(id);

        if (!tarea.getCreador().getId().equals(usuarioActivoService.obtenerUsuarioActivo().getId())) {
            throw ApiException.forbidden("Solo el creador puede borrar.");
        }

        tareaRepo.delete(tarea);
    }


    // Marca una tarea como completada
    @Transactional
    public TareaResponseDTO completarTarea(Integer id) {

        Tarea tarea = obtenerTarea(id);

        Usuario usuario = usuarioActivoService.obtenerUsuarioActivo();

        boolean esDestinatario = tareaReceptorRepo.existsByTareaIdAndEmpleadoId(id, usuario.getEmpleado().getId());

        if (!esDestinatario) {
            throw ApiException.forbidden("No eres destinatario.");
        }

        if (tarea.isEstado()) {
            throw ApiException.conflict("La tarea ya está completada.");
        }

        tarea.setEstado(true);
        tarea.setCompletador(usuario.getEmpleado());
        tarea.setFechaCompletada(OffsetDateTime.now());

        return construirRespuestaTarea(tarea);
    }
}
