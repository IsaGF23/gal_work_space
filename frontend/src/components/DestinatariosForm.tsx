import type { Empleado, Grupo } from "../types";
export interface DestinatariosFormData {
  paraGeneral: boolean;
  gruposDepartamento: number[];
  empleados: number[];
}
interface Props {
  grupos: Grupo[];
  empleados: Empleado[];
  value: DestinatariosFormData;
  permitirPersonales: boolean;
  onChange: (value: DestinatariosFormData) => void;
}

//Componente: muestra selección de destinatarios segun tipo tarjeta.
export function DestinatariosForm({
  grupos,
  empleados,
  value,
  permitirPersonales,
  onChange,
}: Props) {
  const seleccionar =
    (campo: "gruposDepartamento" | "empleados") =>
    (e: React.ChangeEvent<HTMLSelectElement>) =>
      onChange({
        ...value,
        [campo]: Array.from(e.target.selectedOptions, (option) =>
          Number(option.value),
        ),
      });
  return (
    <fieldset className="destinatarios">
      <legend>Seleccionar destinatarios</legend>
      <label className="form-check mb-3">
        <input
          className="form-check-input"
          type="checkbox"
          checked={value.paraGeneral}
          onChange={(e) =>
            onChange({ ...value, paraGeneral: e.target.checked })
          }
        />{" "}
        Para Todos
      </label>
      <label className="form-label">
        Departamentos
        <select
          className="form-select"
          multiple
          disabled={value.paraGeneral}
          value={value.gruposDepartamento.map(String)}
          onChange={seleccionar("gruposDepartamento")}
        >
          {grupos
            .filter((grupo) => grupo.tipo === "departamento")
            .map((grupo) => (
              <option key={grupo.id} value={grupo.id}>
                {grupo.nombre}
              </option>
            ))}
        </select>
      </label>
      {permitirPersonales && (
        <label className="form-label">
          Grupos Personales
          <select
            className="form-select"
            multiple
            disabled={value.paraGeneral}
            value={value.empleados.map(String)}
            onChange={seleccionar("empleados")}
          >
            {empleados.map((empleado) => (
              <option key={empleado.id} value={empleado.id}>
                {empleado.nombre} {empleado.apellido1}
              </option>
            ))}
          </select>
        </label>
      )}
    </fieldset>
  );
}
