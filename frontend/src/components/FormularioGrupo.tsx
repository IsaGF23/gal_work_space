import { useState } from "react";
import type { Empleado } from "../types";

interface Props {
  empleados: Empleado[];
  grupo?: { nombre: string; empleados: number[] };
  guardar: (datos: object) => Promise<void>;
  cerrar: () => void;
}


//Contenido: interior plantilla formulario especifico grupo
export function FormularioGrupo({ empleados, grupo, guardar, cerrar }: Props) {
  const [nombre, setNombre] = useState(grupo?.nombre ?? "");
  const [seleccionados, setSeleccionados] = useState<number[]>(
    grupo?.empleados ?? [],
  );

  const seleccionarParticipantes = (
    event: React.ChangeEvent<HTMLSelectElement>,
  ) => {
    setSeleccionados(
      Array.from(event.target.selectedOptions, (opcion) =>
        Number(opcion.value),
      ),
    );
  };

  return (
    <section className="contenido formulario-pagina">
      <div className="subbarra">
        <h1>Grupos</h1>
      </div>
      <form
        className="panel formulario-panel formulario-grupo"
        onSubmit={async (event) => {
          event.preventDefault();
          await guardar({ nombre, empleados: seleccionados });
        }}
      >
        <h2>{grupo ? "Editar grupo" : "Nuevo grupo"}</h2>
        <label className="form-label">
          Nombre grupo
          <input
            className="form-control"
            required
            maxLength={30}
            value={nombre}
            onChange={(event) => setNombre(event.target.value)}
          />
        </label>
        <fieldset>
          <legend>Participantes</legend>
          <select
            className="form-select"
            multiple
            value={seleccionados.map(String)}
            onChange={seleccionarParticipantes}
            size={Math.min(Math.max(empleados.length, 3), 8)}
            aria-label="Participantes del grupo"
          >
            {empleados.map((empleado) => (
              <option key={empleado.id} value={empleado.id}>
                {empleado.nombre} {empleado.apellido1}
              </option>
            ))}
          </select>
        </fieldset>
        <div className="formulario-acciones">
          <button
            type="button"
            className="btn btn-outline-secondary"
            onClick={cerrar}
          >
            Cancelar
          </button>
          <button className="btn btn-primary">Guardar</button>
        </div>
      </form>
    </section>
  );
}
