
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

    private final GrupoRepository grupos;
    private final EmpleadoRepository empleados;
    private final EmpleadoGrupoRepository empleadoGrupoRelacion;
    private final GrupoMapper grupoMapper;

    @Transactional(readOnly = true)
    public List<GrupoResponseDTO> obtenerGrupos() {
        return grupos.findByTipoOrderByIdAsc(TipoGrupo.departamento)
                .stream()
                .map(this::construirRespuestaGrupo)
                .toList();
    }

    @Transactional(readOnly = true)
    public Grupo obtenerGrupo(Integer id) {
        return grupos.findById(id)
                .orElseThrow(() ->
                        ApiException.notFound("Grupo no encontrado.")
                );
    }

    @Transactional(readOnly = true)
    public GrupoResponseDTO getGrupoResponseDTO(Integer id) {
        return construirRespuestaGrupo(obtenerGrupo(id));
    }

    private GrupoResponseDTO construirRespuestaGrupo(Grupo grupo) {

        List<Integer> empleadosIds =
                empleadoGrupoRelacion.findByGrupoId(grupo.getId())
                        .stream()
                        .map(m -> m.getEmpleado().getId())
                        .toList();

        return grupoMapper.toDTO(grupo, empleadosIds);
    }

    private Grupo obtenerDepartamento(Integer id) {
        Grupo grupo = obtenerGrupo(id);

        if (grupo.getTipo() != TipoGrupo.departamento) {
            throw ApiException.bad(
                    "Solo se pueden usar grupos de departamento."
            );
        }

        return grupo;
    }

    @Transactional
    public GrupoResponseDTO crearGrupo(GrupoCreateDTO dto) {

        String nombre = dto.nombre().trim();
        String ref = generarReferencia(nombre);

        if (grupos.findByNombreGrupo(nombre).isPresent()) {
            throw ApiException.conflict(
                    "El nombre del grupo ya existe."
            );
        }

        if (grupos.findByRefGrupo(ref).isPresent()) {
            throw ApiException.conflict(
                    "La referencia del grupo ya existe."
            );
        }

        Grupo grupo = grupoMapper.toEntity(dto, ref);
        grupo = grupos.save(grupo);

        sincronizarEmpleados(grupo, dto.empleados());

        return construirRespuestaGrupo(grupo);
    }

    @Transactional
    public GrupoResponseDTO actualizarGrupo(
            Integer id,
            GrupoUpdateDTO dto) {

        Grupo grupo = obtenerDepartamento(id);

        String nombre = dto.nombre().trim();
        String ref = generarReferencia(nombre);

        grupos.findByNombreGrupo(nombre)
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw ApiException.conflict(
                            "El nombre del grupo ya existe."
                    );
                });

        grupos.findByRefGrupo(ref)
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw ApiException.conflict(
                            "La referencia del grupo ya existe."
                    );
                });

        grupoMapper.actualizarEntidad(grupo, dto, ref);

        sincronizarEmpleados(grupo, dto.empleados());

        return construirRespuestaGrupo(grupo);
    }

    private String generarReferencia(String nombre) {

        String ref = GeneradorReferenciaGrupo.fromName(nombre);

        if (ref.length() > 30) {
            throw ApiException.bad(
                    "El nombre normalizado del grupo no puede superar 30 caracteres."
            );
        }

        if (ref.equals("gr_")) {
            throw ApiException.bad(
                    "El nombre del grupo debe contener letras o números."
            );
        }

        return ref;
    }

    private void sincronizarEmpleados(
            Grupo grupo,
            List<Integer> empleadosIds) {

        Set<Integer> idsDeseados = empleadosIds == null
                ? Set.of()
                : new HashSet<>(empleadosIds);

        for (Integer empleadoId : idsDeseados) {

            Empleado empleado = empleados.findById(empleadoId)
                    .orElseThrow(() ->
                            ApiException.notFound(
                                    "Empleado no encontrado."
                            )
                    );

            if (!empleadoGrupoRelacion
                    .existsByEmpleadoIdAndGrupoId(
                            empleado.getId(),
                            grupo.getId())) {

                EmpleadoGrupo relacion = new EmpleadoGrupo();
                relacion.setEmpleado(empleado);
                relacion.setGrupo(grupo);

                empleadoGrupoRelacion.save(relacion);
            }
        }

        for (EmpleadoGrupo relacion :
                new ArrayList<>(
                        empleadoGrupoRelacion.findByGrupoId(grupo.getId()))) {

            if (!idsDeseados.contains(
                    relacion.getEmpleado().getId())) {

                empleadoGrupoRelacion.delete(relacion);
            }
        }
    }

    @Transactional
    public void eliminarGrupo(Integer id) {
        obtenerDepartamento(id);
        grupos.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Grupo obtenerGrupoGeneral() {
        return grupos.findByTipo(TipoGrupo.general)
                .orElseThrow(() ->
                        ApiException.notFound(
                                "Grupo general no encontrado."
                        )
                );
    }
}
