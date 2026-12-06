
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

    private final UsuarioActivoService usuarioActivoService;
    private final GrupoRepository grupoRepo;
    private final EmpleadoRepository empleadoRepo;
    private final EmpleadoGrupoRepository empleadoGrupoRepo;
    private final MensajeRepository mensajeRepo;
    private final GrupoMensajeRepository grupoMensajeRepo;
    private final MensajeReceptorRepository mensajeReceptorRepo;
    private final GrupoService grupoService;
    private final MensajeMapper mensajeMapper;


    // Obtiene los mensajes que ha creado el usuario o de los que es destinatario.
    @Transactional(readOnly = true)
    public List<MensajeResponseDTO> obtenerMensajes() {

        Usuario usuario = usuarioActivoService.obtenerUsuarioActivo();
        Integer usuarioId = usuario.getId();
        Integer empleadoId = usuario.getEmpleado().getId();

        return mensajeRepo.findAll().stream()
                .filter(mensaje -> mensaje.getCreador().getId().equals(usuarioId)
                        || mensajeReceptorRepo
                                .findByMensajeId(mensaje.getId())
                                .stream()
                                .anyMatch(receptor -> receptor.getEmpleado().getId()
                                                .equals(empleadoId)))
                .map(this::construirRespuestaMensaje)
                .toList();
    }


    // Busca un mensaje por su ID. Si no existe, devuelve un error.
    @Transactional(readOnly = true)
    public Mensaje obtenerMensaje(Integer id) {
        return mensajeRepo.findById(id)
                .orElseThrow(() -> ApiException.notFound("Mensaje no encontrado."));
    }

    
    // Obtiene los datos de un mensaje y comprueba que el usuario tenga permiso para verlo.
    @Transactional(readOnly = true)
    public MensajeResponseDTO getMensajeResponseDTO(Integer id) {
        
        Mensaje mensaje = obtenerMensaje(id);
        comprobarAcceso(mensaje);

        return construirRespuestaMensaje(mensaje);
    }


    // Comprueba que el usuario sea el creador o uno de los destinatarios del mensaje.
    private void comprobarAcceso(Mensaje mensaje) {

        Usuario usuario = usuarioActivoService.obtenerUsuarioActivo();

        boolean esCreador = mensaje.getCreador().getId().equals(usuario.getId());

        boolean esDestinatario =
                mensajeReceptorRepo.existsByMensajeIdAndEmpleadoId(mensaje.getId(), usuario.getEmpleado().getId());

        if (!esCreador && !esDestinatario) {
            throw ApiException.notFound("Mensaje no encontrado.");
        }
    }


    // Construye la respuesta del mensaje, incluyendo su estado de lectura.
    private MensajeResponseDTO construirRespuestaMensaje(Mensaje mensaje) {

        Usuario usuario = usuarioActivoService.obtenerUsuarioActivo();

        List<MensajeReceptor> receptores = mensajeReceptorRepo.findByMensajeId(mensaje.getId());
        boolean algunLeido = receptores.stream()
                .anyMatch(relacion -> relacion.getFechaLectura() != null);
        Boolean todosLeidos = !receptores.isEmpty()
                && receptores.stream().allMatch(relacion -> relacion.getFechaLectura() != null);

        Boolean leido;

        if (mensaje.getCreador().getId().equals(usuario.getId())) {
            // Para el creador, indica si al menos un destinatario ya lo ha leído.
            leido = algunLeido
                    ? Boolean.TRUE
                    : null;
        } else {
            Optional<MensajeReceptor> receptor =
                    mensajeReceptorRepo.findByMensajeIdAndEmpleadoId(mensaje.getId(), usuario.getEmpleado().getId());
            leido = receptor.map(relacion -> relacion.getFechaLectura() != null).orElse(null);
        }

        return mensajeMapper.toDTO(mensaje, obtenerNombreCompleto(mensaje.getCreador()), leido, todosLeidos);
    }


    // Devuelve el nombre completo de un usuario a partir de sus datos personales.
    private String obtenerNombreCompleto(Usuario usuario) {
        
        Persona persona = usuario.getEmpleado().getPersona();

        return persona.getNombre() + " "
                + persona.getApellido1()
                + (persona.getApellido2() == null
                        || persona.getApellido2().isBlank()
                        ? ""
                        : " " + persona.getApellido2());
    }


    // Crea un mensaje nuevo y guarda sus grupos y empleados destinatarios.
    @Transactional
    public MensajeResponseDTO crearMensaje(MensajeCreateDTO dto) {

        Mensaje mensaje = mensajeMapper.toEntity(dto);
        mensaje.setCreador(usuarioActivoService.obtenerUsuarioActivo());

        mensajeRepo.save(mensaje);

        sincronizarGrupos(mensaje, dto.destinatarios());
        sincronizarDestinatarios(mensaje, dto.destinatarios());

        return construirRespuestaMensaje(mensaje);
    }


    // Actualiza un mensaje si el usuario es su creador y todavía nadie lo ha leído.
    @Transactional
    public MensajeResponseDTO editarMensaje(Integer id, MensajeCreateDTO dto) {
        Mensaje mensaje = obtenerMensaje(id);
        Usuario usuarioActivo = usuarioActivoService.obtenerUsuarioActivo();

        if (!mensaje.getCreador().getId().equals(usuarioActivo.getId())) {
            throw ApiException.forbidden("Solo el creador puede editar el mensaje.");
        }

        if (mensajeReceptorRepo.existsByMensajeIdAndFechaLecturaIsNotNull(id)) {
            throw ApiException.conflict("No se puede editar un mensaje que ya ha sido leído.");
        }

        mensajeMapper.actualizarEntidad(mensaje, dto);

        grupoMensajeRepo.deleteAll(grupoMensajeRepo.findByMensajeId(id));
        grupoMensajeRepo.flush();
        mensajeReceptorRepo.deleteAll(mensajeReceptorRepo.findByMensajeId(id));
        mensajeReceptorRepo.flush();

        sincronizarGrupos(mensaje, dto.destinatarios());
        sincronizarDestinatarios(mensaje, dto.destinatarios());

        return construirRespuestaMensaje(mensaje);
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

                Grupo grupo = grupoRepo.findById(id).orElseThrow(() -> ApiException.notFound("Grupo no encontrado."));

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
            ids.addAll(
                    empleadoGrupoRepo.findByGrupoId(grupoId)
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


    // Guarda la relación entre el mensaje y los grupos seleccionados.
    private void sincronizarGrupos(Mensaje mensaje, DestinatariosDTO destinatarios) {

        for (Integer grupoId : obtenerGrupos(destinatarios)) {
            Grupo grupo = grupoRepo.findById(grupoId)
                    .orElseThrow(() -> ApiException.notFound("Grupo no encontrado."));

            GrupoMensaje relacion = new GrupoMensaje();

            relacion.setMensaje(mensaje);
            relacion.setGrupo(grupo);

            grupoMensajeRepo.save(relacion);
        }
    }


    // Guarda la relación entre el mensaje y cada uno de los empleados destinatarios.
    private void sincronizarDestinatarios(Mensaje mensaje, DestinatariosDTO destinatarios) {

        for (Integer empleadoId : obtenerEmpleadosDestinatarios(destinatarios)) {

            Empleado empleado = empleadoRepo.findById(empleadoId)
                    .orElseThrow(() -> ApiException.notFound("Empleado no encontrado."));

            MensajeReceptor relacion = new MensajeReceptor();

            relacion.setMensaje(mensaje);
            relacion.setEmpleado(empleado);

            mensajeReceptorRepo.save(relacion);
        }
    }


    // Elimina un mensaje
    @Transactional
    public void eliminarMensaje(Integer id) {
        Mensaje mensaje = obtenerMensaje(id);

        if (!mensaje.getCreador().getId().equals(usuarioActivoService.obtenerUsuarioActivo().getId())) {
            throw ApiException.forbidden("Solo el creador puede borrar.");
        }

        mensajeRepo.delete(mensaje);
    }


    // Cambia el estado de lectura del mensaje
    @Transactional
    public boolean marcarComoLeido(Integer id) {
        obtenerMensaje(id);

        Usuario usuario = usuarioActivoService.obtenerUsuarioActivo();

        MensajeReceptor receptor = mensajeReceptorRepo
                        .findByMensajeIdAndEmpleadoId(id, usuario.getEmpleado().getId())
                        .orElseThrow(() -> ApiException.notFound("No eres destinatario."));

        boolean leido = receptor.getFechaLectura() != null;
        receptor.setFechaLectura(leido ? null : OffsetDateTime.now());
        return !leido;
    }
}
