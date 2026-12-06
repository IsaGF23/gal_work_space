
package es.galworkspace.backend.service;

import es.galworkspace.backend.dto.contenidos.DestinatariosDTO;
import es.galworkspace.backend.dto.contenidos.EventoCreateDTO;
import es.galworkspace.backend.dto.contenidos.EventoResponseDTO;
import es.galworkspace.backend.exception.ApiException;
import es.galworkspace.backend.mapper.EventoMapper;
import es.galworkspace.backend.model.*;
import es.galworkspace.backend.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class EventoService {

    private final UsuarioActivoService usuarioActivoService;
    private final GrupoRepository grupoRepo;
    private final EmpleadoGrupoRepository empleadoGrupoRepo;
    private final EventoRepository eventoRepo;
    private final GrupoEventoRepository grupoEventoRepo;
    private final GrupoService grupoService;
    private final EventoMapper eventoMapper;


    // Obtiene los eventos a los que tiene acceso el usuario activo.
    @Transactional(readOnly = true)
    public List<EventoResponseDTO> obtenerEventos() {

        Usuario usuario = usuarioActivoService.obtenerUsuarioActivo();

        Set<Integer> gruposEmpleado = new HashSet<>(empleadoGrupoRepo.findByEmpleadoId(
                        usuario.getEmpleado().getId())
                        .stream()
                        .map(relacion -> relacion.getGrupo().getId())
                        .toList());

        OffsetDateTime ahora = OffsetDateTime.now();

        return eventoRepo.findAll().stream()
                .filter(evento -> evento.getCreador().getId().equals(usuario.getId())
                        || (!evento.getFechaLimite().isBefore(ahora)
                        && grupoEventoRepo
                                .findByEventoId(evento.getId())
                                .stream()
                                .anyMatch(relacion -> gruposEmpleado.contains(relacion.getGrupo().getId()))))
                .map(this::construirRespuestaEvento)
                .toList();
    }

    
    // Busca un evento por su ID.
    @Transactional(readOnly = true)
    public Evento obtenerEvento(Integer id) {

        return eventoRepo.findById(id)
                .orElseThrow(() -> ApiException.notFound("Evento no encontrado."));
    }


    // Obtiene un evento y comprueba que el usuario tenga acceso.
    @Transactional(readOnly = true)
    public EventoResponseDTO getEventoResponseDTO(Integer id) {

        Evento evento = obtenerEvento(id);
        comprobarAcceso(evento);

        return construirRespuestaEvento(evento);
    }


    // Comprueba si el usuario es el creador o pertenece a un grupo destinatario.
    private void comprobarAcceso(Evento evento) {

        Usuario usuario = usuarioActivoService.obtenerUsuarioActivo();

        boolean esCreador = evento.getCreador().getId().equals(usuario.getId());

        boolean noHaVencido = !evento.getFechaLimite().isBefore(OffsetDateTime.now());

        boolean perteneceAGrupoDestinatario = empleadoGrupoRepo
            .findByEmpleadoId(usuario.getEmpleado().getId())
            .stream()
            .map(relacion -> relacion.getGrupo().getId())
            .anyMatch(grupoId -> grupoEventoRepo
                .findByEventoId(evento.getId())
                .stream()
                .anyMatch(relacion -> relacion.getGrupo().getId().equals(grupoId)));

        if (!esCreador && !(noHaVencido && perteneceAGrupoDestinatario)) {
            throw ApiException.notFound("Evento no encontrado.");
        }
    }


    // Convierte un evento a DTO incluyendo el nombre de su creador.
    private EventoResponseDTO construirRespuestaEvento(Evento evento) {

        return eventoMapper.toDTO(evento, obtenerNombreCompleto(evento.getCreador()));
    }


    // Obtiene el nombre completo del usuario a partir de sus datos personales.
    private String obtenerNombreCompleto(Usuario usuario) {

        Persona persona = usuario.getEmpleado().getPersona();

        return persona.getNombre() + " "
                + persona.getApellido1()
                + (persona.getApellido2() == null
                        || persona.getApellido2().isBlank()
                        ? ""
                        : " " + persona.getApellido2());
    }


    // Crea un evento y lo asigna a los grupos destinatarios indicados.
    @Transactional
    public EventoResponseDTO crearEvento(EventoCreateDTO dto) {

        Set<Integer> idsGrupos = obtenerGrupos(dto.destinatarios());

        if (idsGrupos.isEmpty()) {
            throw ApiException.bad("Debe indicar al menos un grupo.");
        }

        Evento evento = eventoMapper.toEntity(dto);
        evento.setCreador(usuarioActivoService.obtenerUsuarioActivo());

        eventoRepo.save(evento);

        sincronizarGrupos(evento, idsGrupos);

        return construirRespuestaEvento(evento);
    }


    // Actualiza un evento y sus grupos destinatarios si el usuario es su creador.
    @Transactional
    public EventoResponseDTO editarEvento(Integer id, EventoCreateDTO dto) {
        Evento evento = obtenerEvento(id);
        Usuario usuarioActivo = usuarioActivoService.obtenerUsuarioActivo();

        if (!evento.getCreador().getId().equals(usuarioActivo.getId())) {
            throw ApiException.forbidden("Solo el creador puede editar el evento.");
        }

        Set<Integer> idsGrupos = obtenerGrupos(dto.destinatarios());

        if (idsGrupos.isEmpty()) {
            throw ApiException.bad("Debe indicar al menos un grupo.");
        }

        eventoMapper.actualizarEntidad(evento, dto);

        grupoEventoRepo.deleteAll(grupoEventoRepo.findByEventoId(id));
        grupoEventoRepo.flush();

        sincronizarGrupos(evento, idsGrupos);

        return construirRespuestaEvento(evento);
    }


    // Obtiene y comprueba los grupos seleccionados como destinatarios.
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


    // Guarda las relaciones entre el evento y los grupos destinatarios.
    private void sincronizarGrupos(Evento evento, Set<Integer> idsGrupos) {

        for (Integer grupoId : idsGrupos) {

            Grupo grupo = grupoRepo.findById(grupoId)
                    .orElseThrow(() -> ApiException.notFound("Grupo no encontrado."));

            GrupoEvento relacion = new GrupoEvento();
            relacion.setEvento(evento);
            relacion.setGrupo(grupo);

            grupoEventoRepo.save(relacion);
        }
    }


    // Elimina un evento si el usuario activo es su creador.
    @Transactional
    public void eliminarEvento(Integer id) {

        Evento evento = obtenerEvento(id);

        if (!evento.getCreador().getId().equals(usuarioActivoService.obtenerUsuarioActivo().getId())) {
            throw ApiException.forbidden("Solo el creador puede borrar.");
        }

        eventoRepo.delete(evento);
    }
}
