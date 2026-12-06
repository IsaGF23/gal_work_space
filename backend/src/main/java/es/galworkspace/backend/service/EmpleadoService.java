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
import org.springframework.web.multipart.MultipartFile;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class EmpleadoService {

    private final EmpleadoRepository empleadoRepo;
    private final PersonaRepository personaRepo;
    private final UsuarioRepository usuarioRepo;
    private final TelefonoRepository telefonoRepo;
    private final EmailRepository emailRepo;
    private final GrupoRepository grupoRepo;
    private final EmpleadoGrupoRepository empleadoGrupoRepo;
    private final PasswordEncoder passwordEncoder;
    private final EmpleadoMapper empleadoMapper;
    private final AlmacenamientoImagenService almacenamientoImagenService;


    // Obtiene todos los empleados
    @Transactional(readOnly = true)
    public List<EmpleadoResponseDTO> obtenerEmpleados() {
        return empleadoRepo.findAllByOrderByIdAsc()
                .stream()
                .map(this::construirRespuestaEmpleado)
                .toList();
    }

    
    // Busca un empleado por su ID
    public Empleado obtenerEmpleado(Integer id) {
        return empleadoRepo.findById(id).orElseThrow(() -> ApiException.notFound("Empleado no encontrado."));
    }


    // Obtiene los datos de un empleado
    @Transactional(readOnly = true)
    public EmpleadoResponseDTO getEmpleadoResponseDTO(Integer id) {
        return construirRespuestaEmpleado(obtenerEmpleado(id));
    }


    // Crea un empleado sin foto
    @Transactional
    public EmpleadoResponseDTO crearEmpleado(EmpleadoCreateDTO dto) {
        return crearEmpleado(dto, null);
    }


    // Crea un empleado con foto
    @Transactional
    public EmpleadoResponseDTO crearEmpleado(EmpleadoCreateDTO dto, MultipartFile foto) {
        
        Persona persona = new Persona();
        persona.setNombre(dto.nombre());
        persona.setApellido1(dto.apellido1());
        persona.setApellido2(dto.apellido2());
        persona.setDocIdentificacion(dto.docIdentificacion());
        persona.setDireccion(dto.direccion());
        personaRepo.save(persona);

        Empleado empleado = empleadoMapper.toEntity(persona, dto);
        if (foto != null && !foto.isEmpty()) {
            empleado.setFoto(almacenamientoImagenService.guardarFotografia(foto));
        }
        empleadoRepo.save(empleado);

        String base = (dto.nombre() + "_" + dto.apellido1()).toLowerCase().replaceAll("[^a-z0-9_]", "");
        String username = base;
        int n = 1;

        while (usuarioRepo.existsByUsername(username))
            username = base + (n++);

        Usuario usuario = new Usuario();
        usuario.setEmpleado(empleado);
        usuario.setUsername(username);
        usuario.setEmailAcceso(username + "@gws.es");
        usuario.setPasswordHash(passwordEncoder.encode("1234"));
        usuario.setRol(Rol.valueOf(dto.rol()));
        usuarioRepo.save(usuario);

        Telefono telefono = new Telefono();
        telefono.setPersona(persona);
        telefono.setNumero(dto.telefono());
        telefonoRepo.save(telefono);

        Email email = new Email();
        email.setPersona(persona);
        email.setEmail(dto.emailContacto());
        emailRepo.save(email);

        Grupo general = grupoRepo.findByTipo(TipoGrupo.general).orElseGet(() -> {
            Grupo grupo = new Grupo();
            grupo.setNombreGrupo("Grupo general");
            grupo.setRefGrupo("gr_general");
            grupo.setTipo(TipoGrupo.general);
            return grupoRepo.save(grupo);
        });

        asociarEmpleadoAGrupo(empleado, general);

        String personalName = obtenerNombreCompleto(persona);
        String personalRef = GeneradorReferenciaGrupo.fromName(personalName);

        if (personalName.length() > 30 || personalRef.length() > 30)
            throw ApiException.bad("El nombre del grupo personal no puede superar 30 caracteres.");

        Grupo personal = new Grupo();
        personal.setNombreGrupo(personalName);
        personal.setRefGrupo(personalRef);
        personal.setTipo(TipoGrupo.personal);
        grupoRepo.save(personal);

        asociarEmpleadoAGrupo(empleado, personal);

        Grupo dep = grupoRepo.findById(dto.grupoDepartamento())
                .orElseThrow(() -> ApiException.notFound("Departamento no encontrado."));

        if (dep.getTipo() != TipoGrupo.departamento)
            throw ApiException.bad("El grupo indicado no es un departamento.");

        asociarEmpleadoAGrupo(empleado, dep);

        return construirRespuestaEmpleado(empleado);
    }


    // Añade la relación entre un empleado y un grupo.
    private void asociarEmpleadoAGrupo(Empleado empleado, Grupo grupo) {
        EmpleadoGrupo empleadoGrupo = new EmpleadoGrupo();
        empleadoGrupo.setEmpleado(empleado);
        empleadoGrupo.setGrupo(grupo);
        empleadoGrupoRepo.save(empleadoGrupo);
    }


    // Actualiza los datos de un empleado sin foto
    @Transactional
    public EmpleadoResponseDTO actualizarEmpleado(Integer id, EmpleadoUpdateDTO dto) {
        return actualizarEmpleado(id, dto, null);
    }


    // Actualiza los datos de un empleado con foto
    @Transactional
    public EmpleadoResponseDTO actualizarEmpleado(Integer id, EmpleadoUpdateDTO dto, MultipartFile foto) {

        Empleado empleado = obtenerEmpleado(id);
        String fotografiaAnterior = empleado.getFoto();

        Persona persona = empleado.getPersona();

        persona.setDireccion(dto.direccion());

        empleadoMapper.actualizarEntidad(empleado, dto);

        if (foto != null && !foto.isEmpty()) {
            empleado.setFoto(almacenamientoImagenService.guardarFotografia(foto));
            borrarFotografiaAnteriorSiNoSeUsa(fotografiaAnterior, id);
        }

        Usuario usuario = usuarioRepo.findByEmpleadoId(id)
            .orElseThrow(() -> ApiException.notFound("Usuario del empleado no encontrado."));

        usuario.setRol(Rol.valueOf(dto.rol()));

        List<Telefono> telefono = telefonoRepo.findByPersonaId(persona.getId());

        if (!telefono.isEmpty())
            telefono.get(0).setNumero(dto.telefono());

        List<Email> email = emailRepo.findByPersonaId(persona.getId());

        if (!email.isEmpty())
            email.get(0).setEmail(dto.emailContacto());

        Grupo departamento = grupoRepo.findById(dto.grupoDepartamento())
                .orElseThrow(() -> ApiException.notFound("Departamento no encontrado."));

        if (departamento.getTipo() != TipoGrupo.departamento)
            throw ApiException.bad("El grupo indicado no es un departamento.");

        Optional<EmpleadoGrupo> currentDepartment = empleadoGrupoRepo.findByEmpleadoId(id).stream()
                .filter(x -> x.getGrupo().getTipo() == TipoGrupo.departamento)
                .findFirst();

        if (currentDepartment.isEmpty() || !currentDepartment.get().getGrupo().getId().equals(departamento.getId())) {
            currentDepartment.ifPresent(empleadoGrupoRepo::delete);
            empleadoGrupoRepo.flush();
            asociarEmpleadoAGrupo(empleado, departamento);
        }

        return construirRespuestaEmpleado(empleado);
    }


    // Valida que la foto no sea utilizada
    private void borrarFotografiaAnteriorSiNoSeUsa(String ruta, Integer empleadoId) {
        if (ruta == null) return;
        boolean usadaPorOtro = empleadoRepo.findAll().stream()
                .anyMatch(otro -> !otro.getId().equals(empleadoId) && ruta.equals(otro.getFoto()));
        if (!usadaPorOtro) almacenamientoImagenService.borrarFotografia(ruta);
    }


    // Cambia el estado del empleado
    @Transactional
    public void modificarEstado(Integer id, EstadoDTO dto) {
        obtenerEmpleado(id).setEstado(EstadoEmpleado.valueOf(dto.estado()));
    }


    // Recoge los datos del empleado y sus relaciones para construir el DTO de respuesta.
    private EmpleadoResponseDTO construirRespuestaEmpleado(Empleado empleado) {

        Persona persona = empleado.getPersona();

        Usuario usuario = usuarioRepo.findByEmpleadoId(empleado.getId())
                .orElseThrow(() -> ApiException.notFound("Usuario del empleado no encontrado."));

        List<String> telefonos = telefonoRepo.findByPersonaId(persona.getId())
                .stream()
                .map(telefono -> telefono.getNumero())
                .toList();

        List<String> emails = emailRepo.findByPersonaId(persona.getId())
                .stream()
                .map(email -> email.getEmail())
                .toList();

        List<Integer> grupos = empleadoGrupoRepo.findByEmpleadoId(empleado.getId())
                .stream()
                .map(x -> x.getGrupo().getId())
                .toList();

        return empleadoMapper.toDTO(
            empleado,
            usuario.getId(),
            usuario.getUsername(),
            usuario.getEmailAcceso(),
            usuario.getRol().name(),
            telefonos,
            emails,
            grupos
        );
    }


    // Junta el nombre y los apellidos de una persona
    private String obtenerNombreCompleto(Persona persona) {
        return Stream.of(persona.getNombre(), persona.getApellido1(), persona.getApellido2())
                .filter(Objects::nonNull)
                .map(s -> s.trim())
                .filter(s -> !s.isEmpty())
                .collect(Collectors.joining(" "));
    }
}
