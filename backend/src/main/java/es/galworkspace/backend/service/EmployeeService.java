package es.galworkspace.backend.service;

import es.galworkspace.backend.dto.empleados.*;
import es.galworkspace.backend.exception.ApiException;
import es.galworkspace.backend.model.*;
import es.galworkspace.backend.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class EmployeeService {
    final EmpleadoRepository er;
    final PersonaRepository pr;
    final UsuarioRepository ur;
    final TelefonoRepository tr;
    final EmailRepository mr;
    final GrupoRepository gr;
    final EmpleadoGrupoRepository egr;
    final PasswordEncoder pe;

    public EmployeeService(EmpleadoRepository e, PersonaRepository p, UsuarioRepository u, TelefonoRepository t,
            EmailRepository m, GrupoRepository g, EmpleadoGrupoRepository x, PasswordEncoder q) {
        er = e;
        pr = p;
        ur = u;
        tr = t;
        mr = m;
        gr = g;
        egr = x;
        pe = q;
    }

    public List<EmpleadoResponseDTO> list() {
        return er.findAllByOrderByIdAsc().stream().map(this::out).toList();
    }

    public Empleado get(Integer id) {
        return er.findById(id).orElseThrow(() -> ApiException.notFound("Empleado no encontrado."));
    }

    public EmpleadoResponseDTO one(Integer id) {
        return out(get(id));
    }

    @Transactional
    public EmpleadoResponseDTO create(EmpleadoCreateDTO d) {
        Persona p = new Persona();
        p.setNombre(d.nombre());
        p.setApellido1(d.apellido1());
        p.setApellido2(d.apellido2());
        p.setDocIdentificacion(d.docIdentificacion());
        p.setDireccion(d.direccion());
        pr.save(p);
        Empleado e = new Empleado();
        e.setPersona(p);
        e.setFechaAlta(d.fechaAlta());
        e.setEstado(EstadoEmpleado.valueOf(d.estado()));
        e.setSueldo(d.sueldo());
        e.setFoto(d.foto());
        er.save(e);
        String base = (d.nombre() + "_" + d.apellido1()).toLowerCase().replaceAll("[^a-z0-9_]", "");
        String u = base;
        int n = 1;
        while (ur.existsByUsername(u))
            u = base + (n++);
        Usuario a = new Usuario();
        a.setEmpleado(e);
        a.setUsername(u);
        a.setEmailAcceso(u + "@gws.es");
        a.setPasswordHash(pe.encode("1234"));
        a.setRol(Rol.valueOf(d.rol()));
        ur.save(a);
        Telefono t = new Telefono();
        t.setPersona(p);
        t.setNumero(d.telefono());
        tr.save(t);
        Email em = new Email();
        em.setPersona(p);
        em.setEmail(d.emailContacto());
        mr.save(em);
        Grupo general = gr.findByTipo(TipoGrupo.general).orElseGet(() -> {
            Grupo x = new Grupo();
            x.setNombreGrupo("Grupo general");
            x.setRefGrupo("gr_general");
            x.setTipo(TipoGrupo.general);
            return gr.save(x);
        });
        add(e, general);
        String personalName = fullName(p);
        String personalRef = GroupReferenceGenerator.fromName(personalName);
        if (personalName.length() > 30 || personalRef.length() > 30)
            throw ApiException.bad("El nombre del grupo personal no puede superar 30 caracteres.");
        Grupo personal = new Grupo();
        personal.setNombreGrupo(personalName);
        personal.setRefGrupo(personalRef);
        personal.setTipo(TipoGrupo.personal);
        gr.save(personal);
        add(e, personal);
        Grupo dep = gr.findById(d.grupoDepartamento())
                .orElseThrow(() -> ApiException.notFound("Departamento no encontrado."));
        if (dep.getTipo() != TipoGrupo.departamento)
            throw ApiException.bad("El grupo indicado no es un departamento.");
        add(e, dep);
        return out(e);
    }

    private void add(Empleado e, Grupo g) {
        var x = new EmpleadoGrupo();
        x.setEmpleado(e);
        x.setGrupo(g);
        egr.save(x);
    }

    @Transactional
    public EmpleadoResponseDTO update(Integer id, EmpleadoUpdateDTO d) {
        Empleado e = get(id);
        Persona p = e.getPersona();
        p.setDireccion(d.direccion());
        e.setEstado(EstadoEmpleado.valueOf(d.estado()));
        e.setSueldo(d.sueldo());
        e.setFoto(d.foto());
        Usuario u = ur.findAll().stream().filter(x -> x.getEmpleado().getId().equals(id)).findFirst().orElseThrow();
        u.setRol(Rol.valueOf(d.rol()));
        var tel = tr.findByPersonaId(p.getId());
        if (!tel.isEmpty())
            tel.get(0).setNumero(d.telefono());
        var em = mr.findByPersonaId(p.getId());
        if (!em.isEmpty())
            em.get(0).setEmail(d.emailContacto());
        Grupo dep = gr.findById(d.grupoDepartamento())
                .orElseThrow(() -> ApiException.notFound("Departamento no encontrado."));
        if (dep.getTipo() != TipoGrupo.departamento)
            throw ApiException.bad("El grupo indicado no es un departamento.");

        var currentDepartment = egr.findByEmpleadoId(id).stream()
                .filter(x -> x.getGrupo().getTipo() == TipoGrupo.departamento)
                .findFirst();
        if (currentDepartment.isEmpty() || !currentDepartment.get().getGrupo().getId().equals(dep.getId())) {
            currentDepartment.ifPresent(egr::delete);
            egr.flush();
            add(e, dep);
        }
        return out(e);
    }

    @Transactional
    public void state(Integer id, EstadoDTO d) {
        get(id).setEstado(EstadoEmpleado.valueOf(d.estado()));
    }

    private EmpleadoResponseDTO out(Empleado e) {
        Persona p = e.getPersona();
        Usuario u = ur.findAll().stream().filter(x -> x.getEmpleado().getId().equals(e.getId())).findFirst()
                .orElse(null);
        return new EmpleadoResponseDTO(e.getId(), p.getId(), p.getNombre(), p.getApellido1(), p.getApellido2(),
                p.getDocIdentificacion(), p.getDireccion(), e.getFechaAlta(), e.getEstado().name(), e.getSueldo(),
                e.getFoto(), u == null ? null : u.getId(), u == null ? null : u.getUsername(),
                u == null ? null : u.getEmailAcceso(), u == null ? null : u.getRol().name(),
                tr.findByPersonaId(p.getId()).stream().map(Telefono::getNumero).toList(),
                mr.findByPersonaId(p.getId()).stream().map(Email::getEmail).toList(),
                egr.findByEmpleadoId(e.getId()).stream().map(x -> x.getGrupo().getId()).toList());
    }

    private String fullName(Persona p) {
        return java.util.stream.Stream.of(p.getNombre(), p.getApellido1(), p.getApellido2())
                .filter(java.util.Objects::nonNull)
                .map(String::trim)
                .filter(x -> !x.isEmpty())
                .reduce((a, b) -> a + " " + b)
                .orElseThrow();
    }
}
