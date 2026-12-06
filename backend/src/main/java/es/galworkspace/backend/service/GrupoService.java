
package es.galworkspace.backend.service;

import es.galworkspace.backend.dto.grupos.*;
import es.galworkspace.backend.exception.ApiException;
import es.galworkspace.backend.mapper.GrupoMapper;
import es.galworkspace.backend.model.*;
import es.galworkspace.backend.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class GrupoService {

    private final GrupoRepository grupoRepo;
    private final EmpleadoRepository empleadoRepo;
    private final EmpleadoGrupoRepository empleadoGrupoRepo;
    private final GrupoMapper grupoMapper;

    

    // Obtiene todos los grupos de tipo departamento.
    @Transactional(readOnly = true)
    public List<GrupoResponseDTO> obtenerGrupos() {
        return grupoRepo.findByTipoOrderByIdAsc(TipoGrupo.departamento)
                .stream()
                .map(this::construirRespuestaGrupo)
                .toList();
    }


    // Busca un grupo por su identificador.
    @Transactional(readOnly = true)
    public Grupo obtenerGrupo(Integer id) {
        return grupoRepo.findById(id)
                .orElseThrow(() -> ApiException.notFound("Grupo no encontrado.")
                );
    }


    // Obtiene un grupo y lo devuelve en formato DTO.
    @Transactional(readOnly = true)
    public GrupoResponseDTO getGrupoResponseDTO(Integer id) {
        return construirRespuestaGrupo(obtenerGrupo(id));
    }

    
    // Prepara los datos del grupo y los empleados que pertenecen a él.
    private GrupoResponseDTO construirRespuestaGrupo(Grupo grupo) {

        List<Integer> empleadosIds = empleadoGrupoRepo.findByGrupoId(grupo.getId())
                        .stream()
                        .map(m -> m.getEmpleado().getId())
                        .toList();

        return grupoMapper.toDTO(grupo, empleadosIds);
    }


    // Comprueba que el grupo indicado sea de tipo departamento.
    private Grupo obtenerDepartamento(Integer id) {
        Grupo grupo = obtenerGrupo(id);

        if (grupo.getTipo() != TipoGrupo.departamento) {
            throw ApiException.bad("Solo se pueden usar grupos de departamento."
            );
        }

        return grupo;
    }


    // Crea un grupo nuevo y añade los empleados seleccionados.
    @Transactional
    public GrupoResponseDTO crearGrupo(GrupoCreateDTO dto) {

        String nombre = dto.nombre().trim();
        String ref = generarReferencia(nombre);

        if (grupoRepo.findByNombreGrupo(nombre).isPresent()) {
            throw ApiException.conflict("El nombre del grupo ya existe.");
        }

        if (grupoRepo.findByRefGrupo(ref).isPresent()) {
            throw ApiException.conflict("La referencia del grupo ya existe.");
        }

        Grupo grupo = grupoMapper.toEntity(dto, ref);
        grupo = grupoRepo.save(grupo);

        sincronizarEmpleados(grupo, dto.empleados());

        return construirRespuestaGrupo(grupo);
    }


    // Actualiza los datos de un grupo y sus empleados.
    @Transactional
    public GrupoResponseDTO actualizarGrupo(Integer id, GrupoUpdateDTO dto) {

        Grupo grupo = obtenerDepartamento(id);

        String nombre = dto.nombre().trim();
        String ref = generarReferencia(nombre);

        grupoRepo.findByNombreGrupo(nombre)
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {throw ApiException.conflict("El nombre del grupo ya existe.");});

        grupoRepo.findByRefGrupo(ref)
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {throw ApiException.conflict("La referencia del grupo ya existe.");});

        grupoMapper.actualizarEntidad(grupo, dto, ref);

        sincronizarEmpleados(grupo, dto.empleados());

        return construirRespuestaGrupo(grupo);
    }


    // Genera la referencia del grupo y comprueba que tenga un formato válido.
    private String generarReferencia(String nombre) {

        String ref = GeneradorReferenciaGrupo.fromName(nombre);

        if (ref.length() > 30) {
            throw ApiException.bad("El nombre normalizado del grupo no puede superar 30 caracteres.");
        }

        if (ref.equals("gr_")) {
            throw ApiException.bad("El nombre del grupo debe contener letras o números.");
        }

        return ref;
    }


    // Actualiza los empleados que pertenecen al grupo según la lista recibida.
    private void sincronizarEmpleados(Grupo grupo, List<Integer> empleadosIds) {

        Set<Integer> idsDeseados = empleadosIds == null
                ? Set.of()
                : new HashSet<>(empleadosIds);

        for (Integer empleadoId : idsDeseados) {

            Empleado empleado = empleadoRepo.findById(empleadoId)
                    .orElseThrow(() -> ApiException.notFound("Empleado no encontrado."));

            if (!empleadoGrupoRepo.existsByEmpleadoIdAndGrupoId(empleado.getId(), grupo.getId())) {

                EmpleadoGrupo relacion = new EmpleadoGrupo();
                relacion.setEmpleado(empleado);
                relacion.setGrupo(grupo);

                empleadoGrupoRepo.save(relacion);
            }
        }

        for (EmpleadoGrupo relacion : new ArrayList<>(empleadoGrupoRepo.findByGrupoId(grupo.getId()))) {

            if (!idsDeseados.contains(relacion.getEmpleado().getId())) {

                empleadoGrupoRepo.delete(relacion);
            }
        }
    }


    // Elimina un grupo de departamento.
    @Transactional
    public void eliminarGrupo(Integer id) {
        obtenerDepartamento(id);
        grupoRepo.deleteById(id);
    }


    // Busca y devuelve el grupo general de la aplicación.
    @Transactional(readOnly = true)
    public Grupo obtenerGrupoGeneral() {
        return grupoRepo.findByTipo(TipoGrupo.general)
                .orElseThrow(() -> ApiException.notFound("Grupo general no encontrado."));
    }
}
