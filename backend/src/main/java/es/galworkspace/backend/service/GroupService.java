package es.galworkspace.backend.service;

import es.galworkspace.backend.dto.grupos.*;
import es.galworkspace.backend.exception.ApiException;
import es.galworkspace.backend.model.*;
import es.galworkspace.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class GroupService {
    final GrupoRepository groups;
    final EmpleadoRepository employees;
    final EmpleadoGrupoRepository memberships;

    public GroupService(GrupoRepository g, EmpleadoRepository e, EmpleadoGrupoRepository m) {
        groups = g;
        employees = e;
        memberships = m;
    }

    public List<GrupoResponseDTO> list() {
        return groups.findByTipoOrderByIdAsc(TipoGrupo.departamento).stream().map(this::out).toList();
    }

    public GrupoResponseDTO get(Integer id) {
        return out(groups.findById(id).orElseThrow(() -> ApiException.notFound("Grupo no encontrado.")));
    }

    private GrupoResponseDTO out(Grupo g) {
        return new GrupoResponseDTO(g.getId(), g.getRefGrupo(), g.getNombreGrupo(), g.getTipo().name(),
                memberships.findByGrupoId(g.getId()).stream().map(x -> x.getEmpleado().getId()).toList());
    }

    private Grupo findDept(Integer id) {
        Grupo g = groups.findById(id).orElseThrow(() -> ApiException.notFound("Grupo no encontrado."));
        if (g.getTipo() != TipoGrupo.departamento)
            throw ApiException.bad("Solo se pueden usar grupos de departamento.");
        return g;
    }

    @Transactional
    public GrupoResponseDTO create(GrupoCreateDTO d) {
        String nombre = visibleName(d.nombre());
        String ref = reference(nombre);
        if (groups.findByNombreGrupo(nombre).isPresent())
            throw ApiException.conflict("El nombre del grupo ya existe.");
        if (groups.findByRefGrupo(ref).isPresent())
            throw ApiException.conflict("La referencia del grupo ya existe.");
        Grupo g = new Grupo();
        g.setNombreGrupo(nombre);
        g.setRefGrupo(ref);
        g.setTipo(TipoGrupo.departamento);
        groups.save(g);
        sync(g, d.empleados());
        return out(g);
    }

    @Transactional
    public GrupoResponseDTO update(Integer id, GrupoCreateDTO d) {
        Grupo g = findDept(id);
        String nombre = visibleName(d.nombre());
        String ref = reference(nombre);
        groups.findByNombreGrupo(nombre).filter(other -> !other.getId().equals(id))
                .ifPresent(other -> { throw ApiException.conflict("El nombre del grupo ya existe."); });
        groups.findByRefGrupo(ref).filter(other -> !other.getId().equals(id))
                .ifPresent(other -> { throw ApiException.conflict("La referencia del grupo ya existe."); });
        g.setNombreGrupo(nombre);
        g.setRefGrupo(ref);
        sync(g, d.empleados());
        return out(g);
    }

    private String visibleName(String value) {
        return value.trim();
    }

    private String reference(String name) {
        String ref = GroupReferenceGenerator.fromName(name);
        if (ref.length() > 30)
            throw ApiException.bad("El nombre normalizado del grupo no puede superar 30 caracteres.");
        if (ref.equals("gr_"))
            throw ApiException.bad("El nombre del grupo debe contener letras o números.");
        return ref;
    }

    private void sync(Grupo g, List<Integer> ids) {
        Set<Integer> wanted = ids == null ? Set.of() : new HashSet<>(ids);
        for (Integer id : wanted) {
            Empleado e = employees.findById(id).orElseThrow(() -> ApiException.notFound("Empleado no encontrado."));
            if (!memberships.existsByEmpleadoIdAndGrupoId(e.getId(), g.getId())) {
                var m = new EmpleadoGrupo();
                m.setEmpleado(e);
                m.setGrupo(g);
                memberships.save(m);
            }
        }
        for (var m : new ArrayList<>(memberships.findByGrupoId(g.getId())))
            if (!wanted.contains(m.getEmpleado().getId()))
                memberships.delete(m);
    }

    @Transactional
    public void delete(Integer id) {
        findDept(id);
        groups.deleteById(id);
    }

    public Grupo general() {
        return groups.findByTipo(TipoGrupo.general)
                .orElseThrow(() -> ApiException.notFound("Grupo general no encontrado."));
    }
}
