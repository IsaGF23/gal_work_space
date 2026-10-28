
package es.galworkspace.backend.service;

import es.galworkspace.backend.dto.contenidos.*;
import es.galworkspace.backend.exception.ApiException;
import es.galworkspace.backend.mapper.MensajeMapper;
import es.galworkspace.backend.model.*;
import es.galworkspace.backend.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class MensajeService {

    private final UsuarioActivoService usuarioActivo;
    private final GrupoRepository grupos;
    private final EmpleadoRepository empleados;
    private final EmpleadoGrupoRepository empleadoGrupoRelacion;
    private final MensajeRepository mensajes;
    private final GrupoMensajeRepository grupoMensajeRelacion;
    private final MensajeReceptorRepository mensajeReceptorRelacion;
    private final GrupoService grupoService;
    private final MensajeMapper mensajeMapper;

    @Transactional(readOnly = true)
    public List<MensajeResponseDTO> obtenerMensajes() {
        Usuario usuario = usuarioActivo.get();
        Integer usuarioId = usuario.getId();
        Integer empleadoId = usuario.getEmpleado().getId();

        return mensajes.findAll().stream()
                .filter(mensaje ->
                        mensaje.getCreador().getId().equals(usuarioId)
                        || mensajeReceptorRelacion
                                .findByMensajeId(mensaje.getId())
                                .stream()
                                .anyMatch(receptor ->
                                        receptor.getEmpleado().getId()
                                                .equals(empleadoId)))
                .map(this::construirRespuestaMensaje)
                .toList();
    }

    @Transactional(readOnly = true)
    public Mensaje obtenerMensaje(Integer id) {
        return mensajes.findById(id)
                .orElseThrow(() ->
                        ApiException.notFound(
                                "Mensaje no encontrado."));
    }

    @Transactional(readOnly = true)
    public MensajeResponseDTO getMensajeResponseDTO(Integer id) {
        Mensaje mensaje = obtenerMensaje(id);
        comprobarAcceso(mensaje);

        return construirRespuestaMensaje(mensaje);
    }

    private void comprobarAcceso(Mensaje mensaje) {
        Usuario usuario = usuarioActivo.get();

        boolean esCreador =
                mensaje.getCreador().getId().equals(usuario.getId());

        boolean esDestinatario =
                mensajeReceptorRelacion
                        .existsByMensajeIdAndEmpleadoId(
                                mensaje.getId(),
                                usuario.getEmpleado().getId());

        if (!esCreador && !esDestinatario) {
            throw ApiException.notFound(
                    "Mensaje no encontrado.");
        }
    }

    private MensajeResponseDTO construirRespuestaMensaje(
            Mensaje mensaje) {

        Usuario usuario = usuarioActivo.get();

        Optional<MensajeReceptor> receptor =
                mensajeReceptorRelacion
                        .findByMensajeIdAndEmpleadoId(
                                mensaje.getId(),
                                usuario.getEmpleado().getId());

        Boolean leido = receptor
                .map(relacion ->
                        relacion.getFechaLectura() != null)
                .orElse(null);

        return mensajeMapper.toDTO(
                mensaje,
                obtenerNombreCompleto(mensaje.getCreador()),
                leido);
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
    public MensajeResponseDTO crearMensaje(
            MensajeCreateDTO dto) {

        Mensaje mensaje = mensajeMapper.toEntity(dto);
        mensaje.setCreador(usuarioActivo.get());

        mensajes.save(mensaje);

        sincronizarGrupos(mensaje, dto.destinatarios());
        sincronizarDestinatarios(mensaje, dto.destinatarios());

        return construirRespuestaMensaje(mensaje);
    }

    private Set<Integer> obtenerGrupos(
            DestinatariosDTO destinatarios) {

        if (destinatarios == null) {
            throw ApiException.bad(
                    "Debe indicar destinatarios.");
        }

        Set<Integer> ids = new LinkedHashSet<>();

        if (destinatarios.paraGeneral()) {
            ids.add(grupoService.obtenerGrupoGeneral().getId());
        }

        if (destinatarios.gruposDepartamento() != null) {
            for (Integer id : destinatarios.gruposDepartamento()) {
                Grupo grupo = grupos.findById(id)
                        .orElseThrow(() ->
                                ApiException.notFound(
                                        "Grupo no encontrado."));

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
                            .map(relacion ->
                                    relacion.getEmpleado().getId())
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
            Mensaje mensaje,
            DestinatariosDTO destinatarios) {

        for (Integer grupoId : obtenerGrupos(destinatarios)) {
            Grupo grupo = grupos.findById(grupoId)
                    .orElseThrow(() ->
                            ApiException.notFound(
                                    "Grupo no encontrado."));

            GrupoMensaje relacion = new GrupoMensaje();
            relacion.setMensaje(mensaje);
            relacion.setGrupo(grupo);

            grupoMensajeRelacion.save(relacion);
        }
    }

    private void sincronizarDestinatarios(
            Mensaje mensaje,
            DestinatariosDTO destinatarios) {

        for (Integer empleadoId :
                obtenerEmpleadosDestinatarios(destinatarios)) {

            Empleado empleado = empleados.findById(empleadoId)
                    .orElseThrow(() ->
                            ApiException.notFound(
                                    "Empleado no encontrado."));

            MensajeReceptor relacion = new MensajeReceptor();
            relacion.setMensaje(mensaje);
            relacion.setEmpleado(empleado);

            mensajeReceptorRelacion.save(relacion);
        }
    }

    @Transactional
    public void eliminarMensaje(Integer id) {
        Mensaje mensaje = obtenerMensaje(id);

        if (!mensaje.getCreador().getId()
                .equals(usuarioActivo.get().getId())) {
            throw ApiException.forbidden(
                    "Solo el creador puede borrar.");
        }

        mensajes.delete(mensaje);
    }

    @Transactional
    public void marcarComoLeido(Integer id) {
        obtenerMensaje(id);

        Usuario usuario = usuarioActivo.get();

        MensajeReceptor receptor =
                mensajeReceptorRelacion
                        .findByMensajeIdAndEmpleadoId(
                                id,
                                usuario.getEmpleado().getId())
                        .orElseThrow(() ->
                                ApiException.notFound(
                                        "No eres destinatario."));

        if (receptor.getFechaLectura() == null) {
            receptor.setFechaLectura(OffsetDateTime.now());
        }
    }
}
