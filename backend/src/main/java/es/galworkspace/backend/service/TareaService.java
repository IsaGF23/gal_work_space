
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

    private final UsuarioActivoService usuarioActivo;
    private final GrupoRepository grupos;
    private final EmpleadoRepository empleados;
    private final EmpleadoGrupoRepository empleadoGrupoRelacion;
    private final TareaRepository tareas;
    private final GrupoTareaRepository grupoTareaRelacion;
    private final TareaReceptorRepository tareaReceptorRelacion;
    private final GrupoService grupoService;
    private final TareaMapper tareaMapper;

    @Transactional(readOnly = true)
    public List<TareaResponseDTO> obtenerTareas() {
        Usuario usuario = usuarioActivo.get();
        Integer usuarioId = usuario.getId();
        Integer empleadoId = usuario.getEmpleado().getId();

        return tareas.findAll().stream()
                .filter(tarea ->
                        tarea.getCreador().getId().equals(usuarioId)
                        || tareaReceptorRelacion.findByTareaId(tarea.getId())
                                .stream()
                                .anyMatch(receptor ->
                                        receptor.getEmpleado().getId().equals(empleadoId)))
                .map(this::construirRespuestaTarea)
                .toList();
    }

    @Transactional(readOnly = true)
    public Tarea obtenerTarea(Integer id) {
        return tareas.findById(id)
                .orElseThrow(() ->
                        ApiException.notFound("Tarea no encontrada."));
    }

    @Transactional(readOnly = true)
    public TareaResponseDTO getTareaResponseDTO(Integer id) {
        Tarea tarea = obtenerTarea(id);
        comprobarAcceso(tarea);
        return construirRespuestaTarea(tarea);
    }

    private void comprobarAcceso(Tarea tarea) {
        Usuario usuario = usuarioActivo.get();

        boolean esCreador =
                tarea.getCreador().getId().equals(usuario.getId());

        boolean esDestinatario =
                tareaReceptorRelacion.existsByTareaIdAndEmpleadoId(
                        tarea.getId(),
                        usuario.getEmpleado().getId());

        if (!esCreador && !esDestinatario) {
            throw ApiException.notFound("Tarea no encontrada.");
        }
    }

    private TareaResponseDTO construirRespuestaTarea(Tarea tarea) {
        return tareaMapper.toDTO(
                tarea,
                obtenerNombreCompleto(tarea.getCreador()));
    }

    private String obtenerNombreCompleto(Usuario usuario) {
        Persona persona = usuario.getEmpleado().getPersona();

        return persona.getNombre() + " "
                + persona.getApellido1()
                + (persona.getApellido2() == null
                        || persona.getApellido2().isBlank()
                        ? ""
                        : " " + persona.getApellido2());
    }

    @Transactional
    public TareaResponseDTO crearTarea(TareaCreateDTO dto) {
        Tarea tarea = tareaMapper.toEntity(dto);

        tarea.setImportancia(Importancia.valueOf(dto.importancia()));
        tarea.setCreador(usuarioActivo.get());
        tarea.setEstado(false);
        tarea.setCompletador(null);
        tarea.setFechaCompletada(null);

        tareas.save(tarea);

        sincronizarGrupos(tarea, dto.destinatarios());
        sincronizarDestinatarios(tarea, dto.destinatarios());

        return construirRespuestaTarea(tarea);
    }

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
                Grupo grupo = grupos.findById(id)
                        .orElseThrow(() ->
                                ApiException.notFound("Grupo no encontrado."));

                if (grupo.getTipo() != TipoGrupo.departamento) {
                    throw ApiException.bad(
                            "Solo se admiten departamentos.");
                }

                ids.add(id);
            }
        }

        return ids;
    }

    private Set<Integer> obtenerEmpleadosDestinatarios(
            DestinatariosDTO destinatarios) {

        Set<Integer> ids = new LinkedHashSet<>();

        for (Integer grupoId : obtenerGrupos(destinatarios)) {
            ids.addAll(
                    empleadoGrupoRelacion.findByGrupoId(grupoId)
                            .stream()
                            .map(relacion -> relacion.getEmpleado().getId())
                            .toList());
        }

        if (destinatarios.empleados() != null) {
            ids.addAll(destinatarios.empleados());
        }

        if (ids.isEmpty()) {
            throw ApiException.bad(
                    "Debe existir al menos un destinatario efectivo.");
        }

        return ids;
    }

    private void sincronizarGrupos(
            Tarea tarea, DestinatariosDTO destinatarios) {

        for (Integer grupoId : obtenerGrupos(destinatarios)) {
            GrupoTarea relacion = new GrupoTarea();
            relacion.setTarea(tarea);
            relacion.setGrupo(grupos.findById(grupoId)
                    .orElseThrow(() ->
                            ApiException.notFound("Grupo no encontrado.")));

            grupoTareaRelacion.save(relacion);
        }
    }

    private void sincronizarDestinatarios(
            Tarea tarea, DestinatariosDTO destinatarios) {

        for (Integer empleadoId :
                obtenerEmpleadosDestinatarios(destinatarios)) {

            Empleado empleado = empleados.findById(empleadoId)
                    .orElseThrow(() ->
                            ApiException.notFound("Empleado no encontrado."));

            TareaReceptor relacion = new TareaReceptor();
            relacion.setTarea(tarea);
            relacion.setEmpleado(empleado);

            tareaReceptorRelacion.save(relacion);
        }
    }

    @Transactional
    public void eliminarTarea(Integer id) {
        Tarea tarea = obtenerTarea(id);

        if (!tarea.getCreador().getId().equals(usuarioActivo.get().getId())) {
            throw ApiException.forbidden(
                    "Solo el creador puede borrar.");
        }

        tareas.delete(tarea);
    }

    @Transactional
    public TareaResponseDTO completarTarea(Integer id) {
        Tarea tarea = obtenerTarea(id);
        Usuario usuario = usuarioActivo.get();

        boolean esDestinatario =
                tareaReceptorRelacion.existsByTareaIdAndEmpleadoId(
                        id, usuario.getEmpleado().getId());

        if (!esDestinatario) {
            throw ApiException.forbidden("No eres destinatario.");
        }

        if (tarea.isEstado()) {
            throw ApiException.conflict(
                    "La tarea ya está completada.");
        }

        tarea.setEstado(true);
        tarea.setCompletador(usuario.getEmpleado());
        tarea.setFechaCompletada(OffsetDateTime.now());

        return construirRespuestaTarea(tarea);
    }
}
