package es.galworkspace.backend.service;

import es.galworkspace.backend.dto.contenidos.*;
import es.galworkspace.backend.exception.ApiException;
import es.galworkspace.backend.model.*;
import es.galworkspace.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;

@Service
public class ContentService {
    final UsuarioActivoService current;
    final GrupoRepository gr;
    final EmpleadoGrupoRepository egr;
    final MensajeRepository mr;
    final GrupoMensajeRepository gmr;
    final MensajeReceptorRepository rr;
    final TareaRepository tr;
    final GrupoTareaRepository gtr;
    final TareaReceptorRepository tir;
    final EventoRepository er;
    final GrupoEventoRepository ger;
    final GrupoService gs;

    public ContentService(UsuarioActivoService c, GrupoRepository g, EmpleadoGrupoRepository x, MensajeRepository m,
            GrupoMensajeRepository gm, MensajeReceptorRepository r, TareaRepository t, GrupoTareaRepository gt,
            TareaReceptorRepository ti, EventoRepository e, GrupoEventoRepository ge, GrupoService z) {
        current = c;
        gr = g;
        egr = x;
        mr = m;
        gmr = gm;
        rr = r;
        tr = t;
        gtr = gt;
        tir = ti;
        er = e;
        ger = ge;
        gs = z;
    }

    private Set<Integer> groups(DestinatariosDTO d) {
        if (d == null)
            throw ApiException.bad("Debe indicar destinatarios.");
        Set<Integer> ids = new LinkedHashSet<>();
        if (d.paraGeneral())
            ids.add(gs.obtenerGrupoGeneral().getId());
        if (d.gruposDepartamento() != null)
            for (Integer i : d.gruposDepartamento()) {
                Grupo g = gr.findById(i).orElseThrow(() -> ApiException.notFound("Grupo no encontrado."));
                if (g.getTipo() != TipoGrupo.departamento)
                    throw ApiException.bad("Solo se admiten departamentos.");
                ids.add(i);
            }
        return ids;
    }

    private Set<Integer> recipients(DestinatariosDTO d) {
        Set<Integer> ids = new LinkedHashSet<>();
        for (Integer gid : groups(d))
            ids.addAll(egr.findByGrupoId(gid).stream().map(x -> x.getEmpleado().getId()).toList());
        if (d.empleados() != null)
            for (Integer id : d.empleados())
                ids.add(id);
        if (ids.isEmpty())
            throw ApiException.bad("Debe existir al menos un destinatario efectivo.");
        return ids;
    }

    private Usuario u() {
        return current.get();
    }

    private String name(Usuario u) {
        return u.getEmpleado().getPersona().getNombre() + " " + u.getEmpleado().getPersona().getApellido1();
    }




    @Transactional
    public EventoResponseDTO createEvent(EventoCreateDTO d) {
        Set<Integer> ids = groups(d.destinatarios());
        if (ids.isEmpty())
            throw ApiException.bad("Debe indicar al menos un grupo.");
        Evento x = new Evento();
        x.setDescripcionFechaEvento(d.descripcion_fecha_evento());
        x.setFechaLimite(d.fecha_limite());
        x.setTitulo(d.titulo());
        x.setDescripcion(d.descripcion());
        x.setCreador(u());
        er.save(x);
        for (Integer gid : ids) {
            var a = new GrupoEvento();
            a.setEvento(x);
            a.setGrupo(gr.findById(gid).orElseThrow());
            ger.save(a);
        }
        return event(x);
    }

    public List<EventoResponseDTO> events() {
        Usuario q = u();
        Set<Integer> mine = new HashSet<>(
                egr.findByEmpleadoId(q.getEmpleado().getId()).stream().map(x -> x.getGrupo().getId()).toList());
        return er.findAll().stream().filter(
                x -> x.getCreador().getId().equals(q.getId()) || (x.getFechaLimite().isAfter(OffsetDateTime.now())
                        || x.getFechaLimite().isEqual(OffsetDateTime.now()))
                        && ger.findByEventoId(x.getId()).stream().anyMatch(y -> mine.contains(y.getGrupo().getId())))
                .map(this::event).toList();
    }

    public EventoResponseDTO event(Integer id) {
        Evento x = er.findById(id).orElseThrow(() -> ApiException.notFound("Evento no encontrado."));
        Usuario q = u();
        boolean visible = x.getCreador().getId().equals(q.getId())
                || events().stream().anyMatch(y -> y.id().equals(id));
        if (!visible)
            throw ApiException.notFound("Evento no encontrado.");
        return event(x);
    }

    private EventoResponseDTO event(Evento x) {
        return new EventoResponseDTO(x.getId(), x.getDescripcionFechaEvento(), x.getFechaLimite(), x.getTitulo(),
                x.getDescripcion(), x.getCreador().getId(), name(x.getCreador()), String.valueOf(x.getCreationDate()));
    }

    public EventoResponseDTO updateEvent(Integer id, EventoUpdateDTO d) {
        Evento x = er.findById(id).orElseThrow(() -> ApiException.notFound("Evento no encontrado."));
        if (!x.getCreador().getId().equals(u().getId()))
            throw ApiException.forbidden("Solo el creador puede editar.");
        x.setDescripcionFechaEvento(d.descripcion_fecha_evento());
        x.setFechaLimite(d.fecha_limite());
        x.setTitulo(d.titulo());
        x.setDescripcion(d.descripcion());
        return event(x);
    }

    public void deleteEvent(Integer id) {
        Evento x = er.findById(id).orElseThrow(() -> ApiException.notFound("Evento no encontrado."));
        if (!x.getCreador().getId().equals(u().getId()))
            throw ApiException.forbidden("Solo el creador puede borrar.");
        er.delete(x);
    }

}
