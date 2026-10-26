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
    final CurrentUser current;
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
    final GroupService gs;

    public ContentService(CurrentUser c, GrupoRepository g, EmpleadoGrupoRepository x, MensajeRepository m,
            GrupoMensajeRepository gm, MensajeReceptorRepository r, TareaRepository t, GrupoTareaRepository gt,
            TareaReceptorRepository ti, EventoRepository e, GrupoEventoRepository ge, GroupService z) {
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
            ids.add(gs.general().getId());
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
    public MensajeResponseDTO createMessage(ContenidoCreateDTO d) {
        Mensaje x = new Mensaje();
        x.setTitulo(d.titulo());
        x.setDescripcion(d.descripcion());
        x.setImportancia(Importancia.valueOf(d.importancia()));
        x.setCreador(u());
        mr.save(x);
        for (Integer gid : groups(d.destinatarios())) {
            var a = new GrupoMensaje();
            a.setMensaje(x);
            a.setGrupo(gr.findById(gid).orElseThrow());
            gmr.save(a);
        }
        for (Integer eid : recipients(d.destinatarios())) {
            var a = new MensajeReceptor();
            a.setMensaje(x);
            a.setEmpleado(new Empleado() {
                {
                    setId(eid);
                }
            });
            rr.save(a);
        }
        return message(x, u());
    }

    public List<MensajeResponseDTO> messages() {
        Usuario q = u();
        return mr.findAll().stream()
                .filter(x -> x.getCreador().getId().equals(q.getId()) || rr.findByMensajeId(x.getId()).stream()
                        .anyMatch(y -> y.getEmpleado().getId().equals(q.getEmpleado().getId())))
                .map(x -> message(x, q)).toList();
    }

    public MensajeResponseDTO message(Integer id) {
        Mensaje x = mr.findById(id).orElseThrow(() -> ApiException.notFound("Mensaje no encontrado."));
        Usuario q = u();
        if (!x.getCreador().getId().equals(q.getId()) && !rr.findByMensajeId(id).stream()
                .anyMatch(y -> y.getEmpleado().getId().equals(q.getEmpleado().getId())))
            throw ApiException.notFound("Mensaje no encontrado.");
        return message(x, q);
    }

    private MensajeResponseDTO message(Mensaje x, Usuario q) {
        var r = rr.findByMensajeIdAndEmpleadoId(x.getId(), q.getEmpleado().getId());
        return new MensajeResponseDTO(x.getId(), x.getTitulo(), x.getDescripcion(), x.getImportancia().name(),
                x.getCreador().getId(), name(x.getCreador()), String.valueOf(x.getCreationDate()),
                r.map(y -> y.getFechaLectura() != null).orElse(null));
    }

    @Transactional
    public MensajeResponseDTO updateMessage(Integer id, ContenidoUpdateDTO d) {
        Mensaje x = mr.findById(id).orElseThrow(() -> ApiException.notFound("Mensaje no encontrado."));
        if (!x.getCreador().getId().equals(u().getId()))
            throw ApiException.forbidden("Solo el creador puede editar.");
        if (rr.existsByMensajeIdAndFechaLecturaIsNotNull(id))
            throw ApiException.conflict("No se puede editar un mensaje ya leído.");
        x.setTitulo(d.titulo());
        x.setDescripcion(d.descripcion());
        x.setImportancia(Importancia.valueOf(d.importancia()));
        return message(x, u());
    }

    public void deleteMessage(Integer id) {
        Mensaje x = mr.findById(id).orElseThrow(() -> ApiException.notFound("Mensaje no encontrado."));
        if (!x.getCreador().getId().equals(u().getId()))
            throw ApiException.forbidden("Solo el creador puede borrar.");
        mr.delete(x);
    }

    @Transactional
    public void read(Integer id) {
        Mensaje x = mr.findById(id).orElseThrow(() -> ApiException.notFound("Mensaje no encontrado."));
        var r = rr.findByMensajeIdAndEmpleadoId(id, u().getEmpleado().getId())
                .orElseThrow(() -> ApiException.notFound("No eres destinatario."));
        if (r.getFechaLectura() == null)
            r.setFechaLectura(OffsetDateTime.now());
    }

    @Transactional
    public TareaResponseDTO createTask(ContenidoCreateDTO d) {
        Tarea x = new Tarea();
        x.setTitulo(d.titulo());
        x.setDescripcion(d.descripcion());
        x.setImportancia(Importancia.valueOf(d.importancia()));
        x.setCreador(u());
        x.setEstado(false);
        tr.save(x);
        for (Integer gid : groups(d.destinatarios())) {
            var a = new GrupoTarea();
            a.setTarea(x);
            a.setGrupo(gr.findById(gid).orElseThrow());
            gtr.save(a);
        }
        for (Integer eid : recipients(d.destinatarios())) {
            var a = new TareaReceptor();
            a.setTarea(x);
            a.setEmpleado(new Empleado() {
                {
                    setId(eid);
                }
            });
            tir.save(a);
        }
        return task(x);
    }

    public List<TareaResponseDTO> tasks() {
        Usuario q = u();
        return tr.findAll().stream()
                .filter(x -> x.getCreador().getId().equals(q.getId()) || tir.findByTareaId(x.getId()).stream()
                        .anyMatch(y -> y.getEmpleado().getId().equals(q.getEmpleado().getId())))
                .map(this::task).toList();
    }

    public TareaResponseDTO task(Integer id) {
        Tarea x = tr.findById(id).orElseThrow(() -> ApiException.notFound("Tarea no encontrada."));
        Usuario q = u();
        if (!x.getCreador().getId().equals(q.getId()) && !tir.findByTareaId(id).stream()
                .anyMatch(y -> y.getEmpleado().getId().equals(q.getEmpleado().getId())))
            throw ApiException.notFound("Tarea no encontrada.");
        return task(x);
    }

    private TareaResponseDTO task(Tarea x) {
        return new TareaResponseDTO(x.getId(), x.getTitulo(), x.getDescripcion(), x.getImportancia().name(),
                x.isEstado(), x.getCreador().getId(), name(x.getCreador()), String.valueOf(x.getCreationDate()),
                x.getCompletador() == null ? null : x.getCompletador().getId(), String.valueOf(x.getFechaCompletada()));
    }

    @Transactional
    public TareaResponseDTO updateTask(Integer id, ContenidoUpdateDTO d) {
        Tarea x = tr.findById(id).orElseThrow(() -> ApiException.notFound("Tarea no encontrada."));
        if (!x.getCreador().getId().equals(u().getId()))
            throw ApiException.forbidden("Solo el creador puede editar.");
        if (x.isEstado())
            throw ApiException.conflict("Una tarea completada no se puede modificar.");
        x.setTitulo(d.titulo());
        x.setDescripcion(d.descripcion());
        x.setImportancia(Importancia.valueOf(d.importancia()));
        return task(x);
    }

    public void deleteTask(Integer id) {
        Tarea x = tr.findById(id).orElseThrow(() -> ApiException.notFound("Tarea no encontrada."));
        if (!x.getCreador().getId().equals(u().getId()))
            throw ApiException.forbidden("Solo el creador puede borrar.");
        tr.delete(x);
    }

    @Transactional
    public TareaResponseDTO complete(Integer id) {
        Tarea x = tr.findById(id).orElseThrow(() -> ApiException.notFound("Tarea no encontrada."));
        if (!tir.existsByTareaIdAndEmpleadoId(id, u().getEmpleado().getId()))
            throw ApiException.forbidden("No eres destinatario.");
        if (x.isEstado())
            throw ApiException.conflict("La tarea ya está completada.");
        x.setEstado(true);
        x.setCompletador(u().getEmpleado());
        x.setFechaCompletada(OffsetDateTime.now());
        return task(x);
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
