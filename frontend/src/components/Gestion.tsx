import type { Empleado, Grupo } from "../types";
interface Props {
  empleados: Empleado[];
  grupos: Grupo[];
  onNuevoGrupo: () => void;
  borrarGrupo: (id: number) => void;
  cambiarEstado: (id: number, estado: string) => void;
}
export function Gestion({
  empleados,
  grupos,
  onNuevoGrupo,
  borrarGrupo,
  cambiarEstado,
}: Props) {
    
  return (
    <section className="contenido">
      <div className="subbarra">
        <h1>Gestión</h1>
        <button className="btn btn-primary" onClick={onNuevoGrupo}>
          Nuevo grupo
        </button>
      </div>
      <div className="row g-4">
        <div className="col-12 col-xl-7">
          <div className="panel">
            <h2>Empleados</h2>
            {empleados.map((e) => (
              <div className="admin-fila" key={e.id}>
                <span>
                  <strong>
                    {e.nombre} {e.apellido1}
                  </strong>
                  <small>
                    {e.emailAcceso} · {e.rol}
                  </small>
                </span>
                <select
                  className="form-select form-select-sm"
                  value={e.estado}
                  onChange={(ev) => cambiarEstado(e.id, ev.target.value)}
                >
                  <option value="activo">Activo</option>
                  <option value="vacaciones">Vacaciones</option>
                  <option value="baja">Baja</option>
                </select>
              </div>
            ))}
          </div>
        </div>
        <div className="col-12 col-xl-5">
          <div className="panel">
            <h2>Departamentos</h2>
            {grupos.map((g) => (
              <div className="admin-fila" key={g.id}>
                <span>
                  <strong>{g.nombre}</strong>
                  <small>{g.empleados.length} participantes</small>
                </span>
                <button
                  className="btn btn-sm btn-danger"
                  onClick={() => borrarGrupo(g.id)}
                >
                  Borrar
                </button>
              </div>
            ))}
          </div>
        </div>
      </div>
    </section>
  );
}
