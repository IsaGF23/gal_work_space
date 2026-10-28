package es.galworkspace.backend.service;

import es.galworkspace.backend.dto.empleados.*;
import es.galworkspace.backend.exception.ApiException;
import es.galworkspace.backend.mapper.EmpleadoMapper;
import es.galworkspace.backend.model.*;
import es.galworkspace.backend.repository.*;
import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class EmpleadoService {

    private final EmpleadoRepository er;
    private final PersonaRepository pr;
    private final UsuarioRepository ur;
    private final TelefonoRepository tr;
    private final EmailRepository mr;
    private final GrupoRepository gr;
    private final EmpleadoGrupoRepository egr;
    private final PasswordEncoder pe;
    private final EmpleadoMapper empleadoMapper;

    @Transactional(readOnly = true)
    public List<EmpleadoResponseDTO> obtenerEmpleados() {
        return er.findAllByOrderByIdAsc()
                .stream()
                .map(this::construirRespuestaEmpleado)
                .toList();
    }

    public Empleado obtenerEmpleado(Integer id) {
        return er.findById(id).orElseThrow(() -> ApiException.notFound("Empleado no encontrado."));
    }

    @Transactional(readOnly = true)
    public EmpleadoResponseDTO getEmpleadoResponseDTO(Integer id) {
        return construirRespuestaEmpleado(obtenerEmpleado(id));
    }

    @Transactional
    public EmpleadoResponseDTO crearEmpleado(EmpleadoCreateDTO d) {
        Persona p = new Persona();
        p.setNombre(d.nombre());
        p.setApellido1(d.apellido1());
        p.setApellido2(d.apellido2());
        p.setDocIdentificacion(d.docIdentificacion());
        p.setDireccion(d.direccion());
        pr.save(p);
        Empleado e = empleadoMapper.toEntity(p, d);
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
        asociarEmpleadoAGrupo(e, general);
        String personalName = obtenerNombreCompleto(p);
        String personalRef = GeneradorReferenciaGrupo.fromName(personalName);
        if (personalName.length() > 30 || personalRef.length() > 30)
            throw ApiException.bad("El nombre del grupo personal no puede superar 30 caracteres.");
        Grupo personal = new Grupo();
        personal.setNombreGrupo(personalName);
        personal.setRefGrupo(personalRef);
        personal.setTipo(TipoGrupo.personal);
        gr.save(personal);
        asociarEmpleadoAGrupo(e, personal);
        Grupo dep = gr.findById(d.grupoDepartamento())
                .orElseThrow(() -> ApiException.notFound("Departamento no encontrado."));
        if (dep.getTipo() != TipoGrupo.departamento)
            throw ApiException.bad("El grupo indicado no es un departamento.");
        asociarEmpleadoAGrupo(e, dep);
        return construirRespuestaEmpleado(e);
    }

    private void asociarEmpleadoAGrupo(Empleado e, Grupo g) {
        var x = new EmpleadoGrupo();
        x.setEmpleado(e);
        x.setGrupo(g);
        egr.save(x);
    }

    @Transactional
    public EmpleadoResponseDTO actualizarEmpleado(Integer id, EmpleadoUpdateDTO d) {
        Empleado e = obtenerEmpleado(id);
        Persona p = e.getPersona();
        p.setDireccion(d.direccion());
        empleadoMapper.actualizarEntidad(e, d);

        Usuario u = ur.findByEmpleadoId(id)
            .orElseThrow(() ->
                ApiException.notFound("Usuario del empleado no encontrado.")
            );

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
            asociarEmpleadoAGrupo(e, dep);
        }
        return construirRespuestaEmpleado(e);
    }

    @Transactional
    public void modificarEstado(Integer id, EstadoDTO d) {
        obtenerEmpleado(id).setEstado(EstadoEmpleado.valueOf(d.estado()));
    }


    private EmpleadoResponseDTO construirRespuestaEmpleado(Empleado e) {
        Persona p = e.getPersona();

        Usuario u = ur.findByEmpleadoId(e.getId())
                .orElseThrow(() ->
                    ApiException.notFound("Usuario del empleado no encontrado.")
                );

        List<String> telefonos = tr.findByPersonaId(p.getId())
                .stream()
                .map(t -> t.getNumero())
                .toList();

        List<String> emails = mr.findByPersonaId(p.getId())
                .stream()
                .map(m -> m.getEmail())
                .toList();

        List<Integer> grupos = egr.findByEmpleadoId(e.getId())
                .stream()
                .map(x -> x.getGrupo().getId())
                .toList();

        return empleadoMapper.toDTO(
            e,
            u.getId(),
            u.getUsername(),
            u.getEmailAcceso(),
            u.getRol().name(),
            telefonos,
            emails,
            grupos
        );
    }


    private String obtenerNombreCompleto(Persona p) {
        return Stream.of(p.getNombre(), p.getApellido1(), p.getApellido2())
                .filter(Objects::nonNull)
                .map(s -> s.trim())
                .filter(s -> !s.isEmpty())
                .collect(Collectors.joining(" "));
    }
}
